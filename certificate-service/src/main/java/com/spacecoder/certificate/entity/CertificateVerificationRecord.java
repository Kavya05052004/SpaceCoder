package com.spacecoder.certificate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "certificate_verification_records")
public class CertificateVerificationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "certificate_code", nullable = false, length = 64)
    private String certificateCode;

    @Column(name = "verified_at", updatable = false)
    private LocalDateTime verifiedAt = LocalDateTime.now();

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    public CertificateVerificationRecord() {}

    public CertificateVerificationRecord(String certificateCode, String ipAddress) {
        this.certificateCode = certificateCode;
        this.ipAddress = ipAddress;
        this.verifiedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCertificateCode() { return certificateCode; }
    public void setCertificateCode(String certificateCode) { this.certificateCode = certificateCode; }

    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
}
