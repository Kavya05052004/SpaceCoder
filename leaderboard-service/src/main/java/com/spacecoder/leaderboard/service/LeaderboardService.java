package com.spacecoder.leaderboard.service;

import com.spacecoder.leaderboard.dto.*;
import com.spacecoder.leaderboard.entity.*;
import com.spacecoder.leaderboard.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    @Autowired
    private LeaderboardEntryRepository entryRepository;

    @Autowired
    private ScoreRecordRepository scoreRecordRepository;

    @Transactional
    public void recordScore(ScoreSubmissionDto dto) {
        Leaderboard leaderboard = leaderboardRepository.findByHackathonId(dto.getHackathonId())
                .orElseGet(() -> {
                    Leaderboard lb = new Leaderboard();
                    lb.setHackathonId(dto.getHackathonId());
                    lb.setTitle("Hackathon #" + dto.getHackathonId() + " Standings");
                    return leaderboardRepository.save(lb);
                });

        if (leaderboard.isFinalized()) {
            throw new IllegalStateException("Leaderboard has been finalized. No further submissions accepted.");
        }

        // Keep highest score per problem
        Optional<ScoreRecord> existingRecord = scoreRecordRepository.findByHackathonIdAndParticipantIdAndProblemId(
                dto.getHackathonId(), dto.getParticipantId(), dto.getProblemId());

        if (existingRecord.isPresent()) {
            ScoreRecord record = existingRecord.get();
            if (dto.getScore() > record.getScore()) {
                record.setScore(dto.getScore());
                scoreRecordRepository.save(record);
            }
        } else {
            ScoreRecord record = new ScoreRecord(dto.getHackathonId(), dto.getParticipantId(), dto.getProblemId(), dto.getScore());
            scoreRecordRepository.save(record);
        }

        // Recalculate participant total
        List<ScoreRecord> allScores = scoreRecordRepository.findByHackathonIdAndParticipantId(
                dto.getHackathonId(), dto.getParticipantId());

        double totalScore = allScores.stream().mapToDouble(ScoreRecord::getScore).sum();
        int problemsSolved = (int) allScores.stream().filter(s -> s.getScore() >= 100.0).count();

        LeaderboardEntry entry = entryRepository.findByLeaderboardAndParticipantId(leaderboard, dto.getParticipantId())
                .orElseGet(() -> {
                    LeaderboardEntry e = new LeaderboardEntry();
                    e.setLeaderboard(leaderboard);
                    e.setParticipantId(dto.getParticipantId());
                    e.setParticipantName(dto.getParticipantName() != null ? dto.getParticipantName() : "Participant " + dto.getParticipantId());
                    e.setTeam(dto.isTeam());
                    return e;
                });

        entry.setTotalScore(totalScore);
        entry.setProblemsSolved(problemsSolved);
        entry.setTotalTimeSpentSeconds(entry.getTotalTimeSpentSeconds() + dto.getTimeSpentSeconds());
        entryRepository.save(entry);

        recalculateRankings(leaderboard);
    }

    @Transactional
    public void recalculateRankings(Leaderboard leaderboard) {
        List<LeaderboardEntry> entries = entryRepository.findByLeaderboardOrderByRankPositionAsc(leaderboard);

        // Sorting rule: totalScore DESC, totalTimeSpent ASC, problemsSolved DESC
        entries.sort(Comparator.comparing(LeaderboardEntry::getTotalScore).reversed()
                .thenComparing(LeaderboardEntry::getTotalTimeSpentSeconds)
                .thenComparing(Comparator.comparing(LeaderboardEntry::getProblemsSolved).reversed()));

        int rank = 1;
        for (LeaderboardEntry entry : entries) {
            entry.setRankPosition(rank++);
            entryRepository.save(entry);
        }

        leaderboard.setUpdatedAt(LocalDateTime.now());
        leaderboardRepository.save(leaderboard);
    }

    @Transactional(readOnly = true)
    public LeaderboardResponse getLeaderboard(Long hackathonId) {
        Leaderboard leaderboard = leaderboardRepository.findByHackathonId(hackathonId)
                .orElseThrow(() -> new IllegalArgumentException("Leaderboard not found for hackathon id: " + hackathonId));

        List<LeaderboardEntry> entries = entryRepository.findByLeaderboardOrderByRankPositionAsc(leaderboard);

        LeaderboardResponse response = new LeaderboardResponse();
        response.setId(leaderboard.getId());
        response.setHackathonId(leaderboard.getHackathonId());
        response.setTitle(leaderboard.getTitle());
        response.setFinalized(leaderboard.isFinalized());
        response.setUpdatedAt(leaderboard.getUpdatedAt());

        response.setRankings(entries.stream().map(e -> new LeaderboardEntryDto(
                e.getParticipantId(),
                e.getParticipantName(),
                e.isTeam(),
                e.getTotalScore(),
                e.getProblemsSolved(),
                e.getTotalTimeSpentSeconds(),
                e.getRankPosition()
        )).collect(Collectors.toList()));

        return response;
    }

    @Transactional
    public LeaderboardResponse finalizeLeaderboard(Long hackathonId) {
        Leaderboard leaderboard = leaderboardRepository.findByHackathonId(hackathonId)
                .orElseThrow(() -> new IllegalArgumentException("Leaderboard not found for hackathon id: " + hackathonId));

        recalculateRankings(leaderboard);
        leaderboard.setFinalized(true);
        leaderboardRepository.save(leaderboard);

        return getLeaderboard(hackathonId);
    }
}
