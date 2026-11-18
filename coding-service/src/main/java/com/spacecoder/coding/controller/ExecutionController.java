package com.spacecoder.coding.controller;

import com.spacecoder.coding.dto.CodeExecutionRequest;
import com.spacecoder.coding.dto.CodeExecutionResponse;
import com.spacecoder.coding.service.Judge0Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/execute")
public class ExecutionController {

    @Autowired
    private Judge0Service judge0Service;

    @PostMapping
    public ResponseEntity<CodeExecutionResponse> executeCode(@Valid @RequestBody CodeExecutionRequest request) {
        CodeExecutionResponse response = judge0Service.executeCode(request);
        return ResponseEntity.ok(response);
    }
}
