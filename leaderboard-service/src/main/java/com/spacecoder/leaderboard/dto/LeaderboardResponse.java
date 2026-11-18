package com.spacecoder.leaderboard.dto;

import java.time.LocalDateTime;
import java.util.List;

public class LeaderboardResponse {
    private Long id;
    private Long hackathonId;
    private String title;
    private boolean isFinalized;
    private LocalDateTime updatedAt;
    private List<LeaderboardEntryDto> rankings;

    public LeaderboardResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getHackathonId() { return hackathonId; }
    public void setHackathonId(Long hackathonId) { this.hackathonId = hackathonId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public boolean isFinalized() { return isFinalized; }
    public void setFinalized(boolean finalized) { isFinalized = finalized; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<LeaderboardEntryDto> getRankings() { return rankings; }
    public void setRankings(List<LeaderboardEntryDto> rankings) { this.rankings = rankings; }
}
