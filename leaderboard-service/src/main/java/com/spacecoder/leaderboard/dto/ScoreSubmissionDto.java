package com.spacecoder.leaderboard.dto;

import jakarta.validation.constraints.NotNull;

public class ScoreSubmissionDto {

    @NotNull(message = "Hackathon ID is required")
    private Long hackathonId;

    @NotNull(message = "Participant ID is required")
    private Long participantId;

    private String participantName;
    private boolean isTeam = false;

    @NotNull(message = "Problem ID is required")
    private Long problemId;

    @NotNull(message = "Score is required")
    private Double score;

    private Long timeSpentSeconds = 0L;

    public ScoreSubmissionDto() {}

    public Long getHackathonId() { return hackathonId; }
    public void setHackathonId(Long hackathonId) { this.hackathonId = hackathonId; }

    public Long getParticipantId() { return participantId; }
    public void setParticipantId(Long participantId) { this.participantId = participantId; }

    public String getParticipantName() { return participantName; }
    public void setParticipantName(String participantName) { this.participantName = participantName; }

    public boolean isTeam() { return isTeam; }
    public void setTeam(boolean team) { isTeam = team; }

    public Long getProblemId() { return problemId; }
    public void setProblemId(Long problemId) { this.problemId = problemId; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Long getTimeSpentSeconds() { return timeSpentSeconds; }
    public void setTimeSpentSeconds(Long timeSpentSeconds) { this.timeSpentSeconds = timeSpentSeconds; }
}
