package com.spacecoder.certificate.service;

import com.spacecoder.certificate.dto.*;
import com.spacecoder.certificate.entity.*;
import com.spacecoder.certificate.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private CertificateVerificationRecordRepository verificationRepository;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Transactional
    public CertificateResponse generateCertificate(GenerateCertificateRequest request) {
        Optional<Certificate> existing = certificateRepository.findByHackathonIdAndUserId(
                request.getHackathonId(), request.getUserId());

        Certificate cert = existing.orElseGet(Certificate::new);
        if (cert.getCertificateCode() == null) {
            cert.setCertificateCode("SC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        }
        cert.setHackathonId(request.getHackathonId());
        cert.setHackathonTitle(request.getHackathonTitle());
        cert.setUserId(request.getUserId());
        cert.setRecipientName(request.getRecipientName());
        cert.setCertificateType(request.getCertificateType());
        cert.setRankAchieved(request.getRankAchieved());
        cert.setIssueDate(LocalDate.now());
        cert.setRevoked(false);

        Certificate saved = certificateRepository.save(cert);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CertificateResponse> getUserCertificates(Long userId) {
        return certificateRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CertificateVerifyResponse verifyCertificate(String certificateCode, String clientIp) {
        Optional<Certificate> opt = certificateRepository.findByCertificateCode(certificateCode);
        if (opt.isEmpty()) {
            return CertificateVerifyResponse.invalid(certificateCode);
        }

        Certificate cert = opt.get();
        if (cert.isRevoked()) {
            CertificateVerifyResponse res = new CertificateVerifyResponse();
            res.setValid(false);
            res.setCertificateCode(certificateCode);
            res.setVerificationStatus("REVOKED");
            return res;
        }

        // Log verification audit record
        verificationRepository.save(new CertificateVerificationRecord(certificateCode, clientIp));

        CertificateVerifyResponse res = new CertificateVerifyResponse();
        res.setValid(true);
        res.setCertificateCode(cert.getCertificateCode());
        res.setRecipientName(cert.getRecipientName());
        res.setHackathonTitle(cert.getHackathonTitle());
        res.setCertificateType(cert.getCertificateType());
        res.setRankAchieved(cert.getRankAchieved());
        res.setIssueDate(cert.getIssueDate());
        res.setVerificationStatus("AUTHENTIC");
        return res;
    }

    @Transactional(readOnly = true)
    public byte[] downloadPdf(String certificateCode) {
        Certificate cert = certificateRepository.findByCertificateCode(certificateCode)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found for code: " + certificateCode));

        if (cert.isRevoked()) {
            throw new IllegalStateException("Certificate has been revoked.");
        }

        return pdfGeneratorService.generateCertificatePdf(cert);
    }

    private CertificateResponse mapToResponse(Certificate c) {
        CertificateResponse res = new CertificateResponse();
        res.setId(c.getId());
        res.setCertificateCode(c.getCertificateCode());
        res.setHackathonId(c.getHackathonId());
        res.setHackathonTitle(c.getHackathonTitle());
        res.setUserId(c.getUserId());
        res.setRecipientName(c.getRecipientName());
        res.setCertificateType(c.getCertificateType());
        res.setRankAchieved(c.getRankAchieved());
        res.setIssueDate(c.getIssueDate());
        res.setRevoked(c.isRevoked());
        res.setDownloadUrl("/api/v1/certificates/download/" + c.getCertificateCode());
        return res;
    }
}
