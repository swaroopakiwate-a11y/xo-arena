package com.xoarena.repository;

import com.xoarena.entity.PlayerStats;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for PlayerStats leaderboard persistence.
 */
public interface PlayerStatsRepository extends JpaRepository<PlayerStats, Long> {

    Optional<PlayerStats> findByPlayerNameIgnoreCase(String playerName);

    List<PlayerStats> findAllByOrderByWinsDescWinRateDescGamesPlayedDesc();
}
