package com.xoarena.entity;

import com.xoarena.model.Difficulty;
import com.xoarena.model.GameMode;
import com.xoarena.model.GameStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * JPA Entity persisting completed Tic-Tac-Toe match results in the H2 database.
 *
 * Java Concept Demonstrated:
 * - DATABASE CONNECTIVITY (JPA/ORM): Maps a Java class to the 'matches' relational table.
 */
@Entity
@Table(name = "matches")
public class MatchRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String gameId;

    @Column(nullable = false, length = 40)
    private String playerXName;

    @Column(nullable = false, length = 40)
    private String playerOName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private GameMode gameMode;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private GameStatus status;

    @Column(length = 40)
    private String winnerName;

    @Column(length = 8)
    private String winnerMark;

    @Column(nullable = false)
    private int moveCount;

    @Column(nullable = false, length = 9)
    private String boardSnapshot;

    @Column(nullable = false)
    private LocalDateTime playedAt;

    public MatchRecord() {
    }

    public MatchRecord(
            String gameId,
            String playerXName,
            String playerOName,
            GameMode gameMode,
            Difficulty difficulty,
            GameStatus status,
            String winnerName,
            String winnerMark,
            int moveCount,
            String boardSnapshot,
            LocalDateTime playedAt) {
        this.gameId = gameId;
        this.playerXName = playerXName;
        this.playerOName = playerOName;
        this.gameMode = gameMode;
        this.difficulty = difficulty;
        this.status = status;
        this.winnerName = winnerName;
        this.winnerMark = winnerMark;
        this.moveCount = moveCount;
        this.boardSnapshot = boardSnapshot;
        this.playedAt = playedAt;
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

    public GameMode getGameMode() {
        return gameMode;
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
