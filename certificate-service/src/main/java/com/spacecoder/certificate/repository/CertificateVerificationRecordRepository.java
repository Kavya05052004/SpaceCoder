package com.spacecoder.certificate.repository;

import com.spacecoder.certificate.entity.CertificateVerificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CertificateVerificationRecordRepository extends JpaRepository<CertificateVerificationRecord, Long> {
    List<CertificateVerificationRecord> findByCertificateCodeOrderByVerifiedAtDesc(String certificateCode);
}
