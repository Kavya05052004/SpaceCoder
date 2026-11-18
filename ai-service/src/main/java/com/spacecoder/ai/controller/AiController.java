package com.spacecoder.ai.controller;

import com.spacecoder.ai.dto.*;
import com.spacecoder.ai.service.AiService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/hint")
    public ResponseEntity<AiResponse> getHint(@Valid @RequestBody AiHintRequest request) {
        AiResponse response = aiService.generateHint(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/explain")
    public ResponseEntity<AiResponse> explainTopicOrCode(@Valid @RequestBody AiExplanationRequest request) {
        AiResponse response = aiService.explainTopicOrCode(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/analyze-error")
    public ResponseEntity<AiResponse> analyzeError(@Valid @RequestBody AiErrorAnalysisRequest request) {
        AiResponse response = aiService.analyzeError(request);
        return ResponseEntity.ok(response);
    }
}
