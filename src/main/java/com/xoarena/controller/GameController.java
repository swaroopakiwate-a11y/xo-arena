package com.xoarena.controller;

import com.xoarena.dto.CreateGameRequest;
import com.xoarena.dto.GameResponse;
import com.xoarena.dto.LeaderboardEntryResponse;
import com.xoarena.dto.MatchHistoryResponse;
import com.xoarena.dto.MoveRequest;
import com.xoarena.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller exposing XO Arena gameplay, leaderboard, and match history endpoints.
 * Connects the HTML/CSS/JS frontend to the Java backend via JSON over HTTP.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * Starts a new Tic-Tac-Toe game (Player vs Player or Player vs Computer).
     */
    @PostMapping("/games")
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gameService.createGame(request));
    }

    /**
     * Retrieves current state of an active or completed game.
     */
    @GetMapping("/games/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable String gameId) {
        return ResponseEntity.ok(gameService.getGame(gameId));
    }

    /**
     * Submits a move for server-side validation and execution.
     */
    @PostMapping("/games/{gameId}/moves")
    public ResponseEntity<GameResponse> makeMove(
            @PathVariable String gameId,
            @Valid @RequestBody MoveRequest request) {
        return ResponseEntity.ok(gameService.makeMove(gameId, request.getRow(), request.getCol()));
    }

    /**
     * Restarts the current game session with the same players and mode.
     */
    @PostMapping("/games/{gameId}/restart")
    public ResponseEntity<GameResponse> restartGame(@PathVariable String gameId) {
        return ResponseEntity.ok(gameService.restartGame(gameId));
    }

    /**
     * Returns player rankings and win/loss/draw statistics from H2.
     */
    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntryResponse>> getLeaderboard() {
        return ResponseEntity.ok(gameService.getLeaderboard());
    }

    /**
     * Returns match history records from H2 ordered by most recent first.
     */
    @GetMapping("/history")
    public ResponseEntity<List<MatchHistoryResponse>> getHistory() {
        return ResponseEntity.ok(gameService.getMatchHistory());
    }
}
