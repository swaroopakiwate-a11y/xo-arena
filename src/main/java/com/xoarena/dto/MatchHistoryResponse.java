package com.xoarena.dto;

import com.xoarena.entity.MatchRecord;
import com.xoarena.model.Difficulty;
import com.xoarena.model.GameMode;
import com.xoarena.model.GameStatus;

import java.time.LocalDateTime;

/**
 * Response DTO representing a historical match record.
 */
public class MatchHistoryResponse {

    private final Long id;
    private final String gameId;
    private final String playerXName;
    private final String playerOName;
    private final GameMode mode;
    private final Difficulty difficulty;
    private final GameStatus status;
    private final String winnerName;
    private final String winnerMark;
    private final int moveCount;
    private final String boardSnapshot;
    private final LocalDateTime playedAt;

    public MatchHistoryResponse(MatchRecord record) {
        this.id = record.getId();
        this.gameId = record.getGameId();
        this.playerXName = record.getPlayerXName();
        this.playerOName = record.getPlayerOName();
        this.mode = record.getGameMode();
        this.difficulty = record.getDifficulty();
        this.status = record.getStatus();
        this.winnerName = record.getWinnerName();
        this.winnerMark = record.getWinnerMark();
        this.moveCount = record.getMoveCount();
        this.boardSnapshot = record.getBoardSnapshot();
        this.playedAt = record.getPlayedAt();
    }

    public Long getId() {
        return id;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerXName() {
        return playerXName;
    }

    public String getPlayerOName() {
        return playerOName;
    }

    public GameMode getMode() {
        return mode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public GameStatus getStatus() {
        return status;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public String getWinnerMark() {
        return winnerMark;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public String getBoardSnapshot() {
        return boardSnapshot;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}
