package com.spacecoder.certificate.dto;

import com.spacecoder.certificate.entity.CertificateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class GenerateCertificateRequest {

    @NotNull(message = "Hackathon ID is required")
    private Long hackathonId;

    @NotBlank(message = "Hackathon title is required")
    private String hackathonTitle;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Recipient name is required")
    private String recipientName;

    @NotNull(message = "Certificate type is required")
    private CertificateType certificateType;

    private Integer rankAchieved;

    public GenerateCertificateRequest() {}

    public Long getHackathonId() { return hackathonId; }
    public void setHackathonId(Long hackathonId) { this.hackathonId = hackathonId; }

    public String getHackathonTitle() { return hackathonTitle; }
    public void setHackathonTitle(String hackathonTitle) { this.hackathonTitle = hackathonTitle; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public CertificateType getCertificateType() { return certificateType; }
    public void setCertificateType(CertificateType certificateType) { this.certificateType = certificateType; }

    public Integer getRankAchieved() { return rankAchieved; }
    public void setRankAchieved(Integer rankAchieved) { this.rankAchieved = rankAchieved; }
}
