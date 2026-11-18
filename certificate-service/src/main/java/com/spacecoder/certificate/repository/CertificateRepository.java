package com.spacecoder.certificate.repository;

import com.spacecoder.certificate.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByCertificateCode(String certificateCode);
    List<Certificate> findByUserId(Long userId);
    Optional<Certificate> findByHackathonIdAndUserId(Long hackathonId, Long userId);
}
