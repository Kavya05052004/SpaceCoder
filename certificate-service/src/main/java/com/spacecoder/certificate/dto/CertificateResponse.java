package com.spacecoder.certificate.dto;

import com.spacecoder.certificate.entity.CertificateType;
import java.time.LocalDate;

public class CertificateResponse {
    private Long id;
    private String certificateCode;
    private Long hackathonId;
    private String hackathonTitle;
    private Long userId;
    private String recipientName;
    private CertificateType certificateType;
    private Integer rankAchieved;
    private LocalDate issueDate;
    private boolean isRevoked;
    private String downloadUrl;

    public CertificateResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCertificateCode() { return certificateCode; }
    public void setCertificateCode(String certificateCode) { this.certificateCode = certificateCode; }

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

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public boolean isRevoked() { return isRevoked; }
    public void setRevoked(boolean revoked) { isRevoked = revoked; }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
}
