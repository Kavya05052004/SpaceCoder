package com.spacecoder.certificate.dto;

import com.spacecoder.certificate.entity.CertificateType;
import java.time.LocalDate;

public class CertificateVerifyResponse {
    private boolean valid;
    private String certificateCode;
    private String recipientName;
    private String hackathonTitle;
    private CertificateType certificateType;
    private Integer rankAchieved;
    private LocalDate issueDate;
    private String verificationStatus;

    public CertificateVerifyResponse() {}

    public static CertificateVerifyResponse invalid(String code) {
        CertificateVerifyResponse res = new CertificateVerifyResponse();
        res.setValid(false);
        res.setCertificateCode(code);
        res.setVerificationStatus("INVALID_OR_NOT_FOUND");
        return res;
    }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public String getCertificateCode() { return certificateCode; }
    public void setCertificateCode(String certificateCode) { this.certificateCode = certificateCode; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getHackathonTitle() { return hackathonTitle; }
    public void setHackathonTitle(String hackathonTitle) { this.hackathonTitle = hackathonTitle; }

    public CertificateType getCertificateType() { return certificateType; }
    public void setCertificateType(CertificateType certificateType) { this.certificateType = certificateType; }

    public Integer getRankAchieved() { return rankAchieved; }
    public void setRankAchieved(Integer rankAchieved) { this.rankAchieved = rankAchieved; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
}
