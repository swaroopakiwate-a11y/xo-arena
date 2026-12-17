package com.xoarena.repository;

import com.xoarena.entity.MatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA Repository for MatchRecord persistence and history queries.
 */
public interface MatchRecordRepository extends JpaRepository<MatchRecord, Long> {

    List<MatchRecord> findAllByOrderByPlayedAtDesc();
}
