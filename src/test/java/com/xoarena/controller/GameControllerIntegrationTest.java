package com.xoarena.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GameControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullPvpMatchPersistsToH2LeaderboardAndHistoryAndValidatesMoves() throws Exception {
        String createPayload = """
                {
                  "mode": "PVP",
                  "playerXName": "VivaAlice",
                  "playerOName": "VivaBob"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andReturn();

        String gameId = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("gameId").asText();

        // X plays (0,0)
        mockMvc.perform(post("/api/games/{id}/moves", gameId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"row\":0,\"col\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentTurn").value("O"));

        // Duplicate move at (0,0) must fail with HTTP 400
        mockMvc.perform(post("/api/games/{id}/moves", gameId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"row\":0,\"col\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("already occupied")));

        // Finish X win: O(1,0), X(0,1), O(1,1), X(0,2)
        int[][] moves = {{1, 0}, {0, 1}, {1, 1}, {0, 2}};
        String lastResponse = "";
        for (int[] m : moves) {
            MvcResult res = mockMvc.perform(post("/api/games/{id}/moves", gameId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(String.format("{\"row\":%d,\"col\":%d}", m[0], m[1])))
                    .andExpect(status().isOk())
                    .andReturn();
            lastResponse = res.getResponse().getContentAsString();
        }

        JsonNode finalJson = objectMapper.readTree(lastResponse);
        org.junit.jupiter.api.Assertions.assertEquals("X_WON", finalJson.get("status").asText());
        org.junit.jupiter.api.Assertions.assertEquals("VivaAlice", finalJson.get("winnerName").asText());

        // Move after game ended must fail with HTTP 400
        mockMvc.perform(post("/api/games/{id}/moves", gameId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"row\":2,\"col\":2}"))
                .andExpect(status().isBadRequest());

        // Verify H2 persistence in Leaderboard and History
        mockMvc.perform(get("/api/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].playerName", hasItems("VivaAlice", "VivaBob")));

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].winnerName").value("VivaAlice"));
    }
}
