package com.xoarena.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * JPA Entity tracking cumulative wins, losses, draws, and win rate per player in H2.
 */
@Entity
@Table(name = "player_stats")
public class PlayerStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String playerName;

    @Column(nullable = false)
    private boolean computer;

    @Column(nullable = false)
    private int wins;

    @Column(nullable = false)
    private int losses;

    @Column(nullable = false)
    private int draws;

    @Column(nullable = false)
    private int gamesPlayed;

    @Column(nullable = false)
    private double winRate;

    @Column(nullable = false)
    private LocalDateTime lastPlayedAt;

    public PlayerStats() {
    }

    public PlayerStats(String playerName, boolean computer) {
        this.playerName = playerName;
        this.computer = computer;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
        this.gamesPlayed = 0;
        this.winRate = 0.0;
        this.lastPlayedAt = LocalDateTime.now();
    }

    public void recordWin() {
        this.wins++;
        this.gamesPlayed++;
        recalculateWinRate();
        this.lastPlayedAt = LocalDateTime.now();
    }

    public void recordLoss() {
        this.losses++;
        this.gamesPlayed++;
        recalculateWinRate();
        this.lastPlayedAt = LocalDateTime.now();
    }

    public void recordDraw() {
        this.draws++;
        this.gamesPlayed++;
        recalculateWinRate();
        this.lastPlayedAt = LocalDateTime.now();
    }

    private void recalculateWinRate() {
        this.winRate = gamesPlayed == 0 ? 0.0 : Math.round((wins * 1000.0) / gamesPlayed) / 10.0;
    }

    public Long getId() {
        return id;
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
