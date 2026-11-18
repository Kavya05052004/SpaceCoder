package com.spacecoder.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TeamCreateRequest {

    @NotNull(message = "Hackathon ID is required")
    private Long hackathonId;

    @NotBlank(message = "Team name is required")
    private String name;

    @NotNull(message = "Team leader ID is required")
    private Long teamLeaderId;

    public TeamCreateRequest() {}

    public Long getHackathonId() { return hackathonId; }
    public void setHackathonId(Long hackathonId) { this.hackathonId = hackathonId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getTeamLeaderId() { return teamLeaderId; }
    public void setTeamLeaderId(Long teamLeaderId) { this.teamLeaderId = teamLeaderId; }
}
