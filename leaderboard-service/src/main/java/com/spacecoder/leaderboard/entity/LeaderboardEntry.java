package com.spacecoder.leaderboard.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "leaderboard_entries")
public class LeaderboardEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leaderboard_id", nullable = false)
    @JsonIgnore
    private Leaderboard leaderboard;

    @Column(name = "participant_id", nullable = false)
    private Long participantId;

    @Column(name = "participant_name", nullable = false, length = 100)
    private String participantName;

    @Column(name = "is_team", nullable = false)
    private boolean isTeam = false;

    @Column(name = "total_score", nullable = false)
    private Double totalScore = 0.0;

    @Column(name = "problems_solved", nullable = false)
    private Integer problemsSolved = 0;

    @Column(name = "total_time_spent_seconds", nullable = false)
    private Long totalTimeSpentSeconds = 0L;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition = 0;

    public LeaderboardEntry() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Leaderboard getLeaderboard() { return leaderboard; }
    public void setLeaderboard(Leaderboard leaderboard) { this.leaderboard = leaderboard; }

    public Long getParticipantId() { return participantId; }
    public void setParticipantId(Long participantId) { this.participantId = participantId; }

    public String getParticipantName() { return participantName; }
    public void setParticipantName(String participantName) { this.participantName = participantName; }

    public boolean isTeam() { return isTeam; }
    public void setTeam(boolean team) { isTeam = team; }

    public Double getTotalScore() { return totalScore; }
    public void setTotalScore(Double totalScore) { this.totalScore = totalScore; }

    public Integer getProblemsSolved() { return problemsSolved; }
    public void setProblemsSolved(Integer problemsSolved) { this.problemsSolved = problemsSolved; }

    public Long getTotalTimeSpentSeconds() { return totalTimeSpentSeconds; }
    public void setTotalTimeSpentSeconds(Long totalTimeSpentSeconds) { this.totalTimeSpentSeconds = totalTimeSpentSeconds; }

    public Integer getRankPosition() { return rankPosition; }
    public void setRankPosition(Integer rankPosition) { this.rankPosition = rankPosition; }
}
