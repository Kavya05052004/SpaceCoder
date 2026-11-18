package com.spacecoder.leaderboard.repository;

import com.spacecoder.leaderboard.entity.ScoreRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScoreRecordRepository extends JpaRepository<ScoreRecord, Long> {
    List<ScoreRecord> findByHackathonIdAndParticipantId(Long hackathonId, Long participantId);
    Optional<ScoreRecord> findByHackathonIdAndParticipantIdAndProblemId(Long hackathonId, Long participantId, Long problemId);
}
