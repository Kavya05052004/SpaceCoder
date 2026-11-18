package com.spacecoder.certificate.controller;

import com.spacecoder.certificate.dto.*;
import com.spacecoder.certificate.service.CertificateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/certificates")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @PostMapping("/generate")
    public ResponseEntity<CertificateResponse> generateCertificate(
            @Valid @RequestBody GenerateCertificateRequest request) {
        CertificateResponse response = certificateService.generateCertificate(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CertificateResponse>> getUserCertificates(@PathVariable Long userId) {
        List<CertificateResponse> certificates = certificateService.getUserCertificates(userId);
        return ResponseEntity.ok(certificates);
    }

    @GetMapping("/verify/{certificateCode}")
    public ResponseEntity<CertificateVerifyResponse> verifyCertificate(
            @PathVariable String certificateCode,
            HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        CertificateVerifyResponse response = certificateService.verifyCertificate(certificateCode, clientIp);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{certificateCode}")
    public ResponseEntity<byte[]> downloadCertificate(@PathVariable String certificateCode) {
        byte[] pdfBytes = certificateService.downloadPdf(certificateCode);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"certificate_" + certificateCode + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
