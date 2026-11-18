package com.spacecoder.certificate.service;

import com.spacecoder.certificate.entity.Certificate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfGeneratorService {

    public byte[] generateCertificatePdf(Certificate cert) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            List<Long> offsets = new ArrayList<>();

            // 1. PDF Header
            write(out, "%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n");

            // Obj 1: Catalog
            offsets.add((long) out.size());
            write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

            // Obj 2: Pages
            offsets.add((long) out.size());
            write(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

            // Obj 4: Font Helvetica-Bold
            offsets.add((long) out.size());
            write(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n");

            // Obj 5: Font Helvetica
            offsets.add((long) out.size());
            write(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

            // Obj 6: Content Stream (Certificate Visuals)
            StringBuilder stream = new StringBuilder();
            // Outer Border
            stream.append("0.2 0.4 0.8 RG\n"); // Blue border
            stream.append("3 w\n");
            stream.append("30 30 782 535 re S\n");

            // Inner Accent Border
            stream.append("0.8 0.6 0.1 RG\n"); // Gold inner border
            stream.append("1.5 w\n");
            stream.append("36 36 770 523 re S\n");

            // Header Title
            stream.append("BT\n/F1 28 Tf\n0.1 0.2 0.5 rg\n");
            stream.append("250 480 Td (SPACE CODER PLATFORM) Tj\nET\n");

            stream.append("BT\n/F1 20 Tf\n0.2 0.2 0.2 rg\n");
            stream.append("270 440 Td (CERTIFICATE OF ").append(cert.getCertificateType().name().replace("_", " ")).append(") Tj\nET\n");

            // Subtitle
            stream.append("BT\n/F2 14 Tf\n0.4 0.4 0.4 rg\n");
            stream.append("330 400 Td (This is proudly presented to) Tj\nET\n");

            // Recipient Name
            stream.append("BT\n/F1 26 Tf\n0.8 0.4 0.0 rg\n");
            stream.append("260 350 Td (").append(escapePdf(cert.getRecipientName())).append(") Tj\nET\n");

            // Details
            stream.append("BT\n/F2 13 Tf\n0.3 0.3 0.3 rg\n");
            stream.append("180 300 Td (for outstanding participation and achievement in the hackathon:) Tj\nET\n");

            stream.append("BT\n/F1 16 Tf\n0.1 0.2 0.4 rg\n");
            stream.append("240 260 Td (").append(escapePdf(cert.getHackathonTitle())).append(") Tj\nET\n");

            if (cert.getRankAchieved() != null) {
                stream.append("BT\n/F1 14 Tf\n0.0 0.5 0.2 rg\n");
                stream.append("350 220 Td (Official Standing: Rank #").append(cert.getRankAchieved()).append(") Tj\nET\n");
            }

            // Footer / Metadata / Verification Code
            stream.append("BT\n/F2 10 Tf\n0.5 0.5 0.5 rg\n");
            stream.append("60 80 Td (Issue Date: ").append(cert.getIssueDate()).append(") Tj\nET\n");

            stream.append("BT\n/F2 10 Tf\n0.5 0.5 0.5 rg\n");
            stream.append("480 80 Td (Verification Code: ").append(cert.getCertificateCode()).append(") Tj\nET\n");

            byte[] streamBytes = stream.toString().getBytes(StandardCharsets.US_ASCII);

            offsets.add((long) out.size());
            write(out, "6 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
            out.write(streamBytes);
            write(out, "\nendstream\nendobj\n");

            // Obj 3: Page (Landscape 842 x 595 - A4)
            offsets.add((long) out.size());
            write(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] "
                    + "/Contents 6 0 R /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> >>\nendobj\n");

            // XRef Table
            long xrefOffset = out.size();
            write(out, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
            for (Long offset : offsets) {
                write(out, String.format("%010d 00000 n \n", offset));
            }

            // Trailer
            write(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");

            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF certificate", e);
        }
    }

    private void write(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }

    private String escapePdf(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}
