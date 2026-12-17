package com.xoarena.dto;

import com.xoarena.entity.PlayerStats;

import java.time.LocalDateTime;

/**
 * Response DTO representing a ranked row on the XO Arena Leaderboard.
 */
public class LeaderboardEntryResponse {

    private final int rank;
    private final String playerName;
    private final boolean computer;
    private final int wins;
    private final int losses;
    private final int draws;
    private final int gamesPlayed;
    private final double winRate;
    private final LocalDateTime lastPlayedAt;

    public LeaderboardEntryResponse(int rank, PlayerStats stats) {
        this.rank = rank;
        this.playerName = stats.getPlayerName();
        this.computer = stats.isComputer();
        this.wins = stats.getWins();
        this.losses = stats.getLosses();
        this.draws = stats.getDraws();
        this.gamesPlayed = stats.getGamesPlayed();
        this.winRate = stats.getWinRate();
        this.lastPlayedAt = stats.getLastPlayedAt();
    }

    public int getRank() {
        return rank;
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isComputer() {
        return computer;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getDraws() {
        return draws;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public double getWinRate() {
        return winRate;
    }

    public LocalDateTime getLastPlayedAt() {
        return lastPlayedAt;
    }
}
