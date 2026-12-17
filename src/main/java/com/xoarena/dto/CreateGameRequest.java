package com.xoarena.dto;

import com.xoarena.model.Difficulty;
import com.xoarena.model.GameMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a new XO Arena match.
 */
public class CreateGameRequest {

    @NotNull(message = "Game mode (PVP or PVC) is required")
    private GameMode mode;

    private Difficulty difficulty = Difficulty.MEDIUM;

    @Size(max = 30, message = "Player X name must be at most 30 characters")
    private String playerXName;

    @Size(max = 30, message = "Player O name must be at most 30 characters")
    private String playerOName;

    private String humanMark = "X";

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = mode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getPlayerXName() {
        return playerXName;
    }

    public void setPlayerXName(String playerXName) {
        this.playerXName = playerXName;
    }

    public String getPlayerOName() {
        return playerOName;
    }

    public void setPlayerOName(String playerOName) {
        this.playerOName = playerOName;
    }

    public String getHumanMark() {
        return humanMark;
    }

    public void setHumanMark(String humanMark) {
        this.humanMark = humanMark;
    }
}
