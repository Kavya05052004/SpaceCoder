package com.spacecoder.coding.controller;

import com.spacecoder.coding.dto.SubmissionRequest;
import com.spacecoder.coding.dto.SubmissionResponse;
import com.spacecoder.coding.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/submissions")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

    @PostMapping
    public ResponseEntity<SubmissionResponse> submitSolution(@Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.submitSolution(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SubmissionResponse>> getUserSubmissions(@PathVariable Long userId) {
        List<SubmissionResponse> submissions = submissionService.getUserSubmissions(userId);
        return ResponseEntity.ok(submissions);
    }
}
