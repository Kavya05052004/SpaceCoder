package com.spacecoder.hackathon.dto;

import java.time.LocalDateTime;
import java.util.List;

public class TeamResponse {
    private Long id;
    private Long hackathonId;
    private String name;
    private Long teamLeaderId;
    private String inviteCode;
    private List<Long> memberUserIds;
    private LocalDateTime createdAt;

    public TeamResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getHackathonId() { return hackathonId; }
    public void setHackathonId(Long hackathonId) { this.hackathonId = hackathonId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getTeamLeaderId() { return teamLeaderId; }
    public void setTeamLeaderId(Long teamLeaderId) { this.teamLeaderId = teamLeaderId; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public List<Long> getMemberUserIds() { return memberUserIds; }
    public void setMemberUserIds(List<Long> memberUserIds) { this.memberUserIds = memberUserIds; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
