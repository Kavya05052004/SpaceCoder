package com.spacecoder.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class JoinTeamRequest {

    @NotBlank(message = "Invite code is required")
    private String inviteCode;

    @NotNull(message = "User ID is required")
    private Long userId;

    public JoinTeamRequest() {}

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
