package com.spacecoder.leaderboard.dto;

public class LeaderboardEntryDto {
    private Long participantId;
    private String participantName;
    private boolean isTeam;
    private Double totalScore;
    private Integer problemsSolved;
    private Long totalTimeSpentSeconds;
    private Integer rank;

    public LeaderboardEntryDto() {}

    public LeaderboardEntryDto(Long participantId, String participantName, boolean isTeam,
                               Double totalScore, Integer problemsSolved, Long totalTimeSpentSeconds, Integer rank) {
        this.participantId = participantId;
        this.participantName = participantName;
        this.isTeam = isTeam;
        this.totalScore = totalScore;
        this.problemsSolved = problemsSolved;
        this.totalTimeSpentSeconds = totalTimeSpentSeconds;
        this.rank = rank;
    }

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

    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
}
