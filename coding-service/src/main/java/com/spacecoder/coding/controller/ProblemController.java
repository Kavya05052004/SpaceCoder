package com.spacecoder.coding.controller;

import com.spacecoder.coding.dto.ProblemRequest;
import com.spacecoder.coding.dto.ProblemResponse;
import com.spacecoder.coding.entity.Difficulty;
import com.spacecoder.coding.service.ProblemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/problems")
public class ProblemController {

    @Autowired
    private ProblemService problemService;

    @GetMapping
    public ResponseEntity<List<ProblemResponse>> getAllProblems(
            @RequestParam(required = false) Difficulty difficulty) {
        List<ProblemResponse> problems = problemService.getAllProblems(difficulty);
        return ResponseEntity.ok(problems);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProblemResponse> getProblemById(@PathVariable Long id) {
        ProblemResponse problem = problemService.getProblemById(id);
        return ResponseEntity.ok(problem);
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProblemResponse> getProblemBySlug(@PathVariable String slug) {
        ProblemResponse problem = problemService.getProblemBySlug(slug);
        return ResponseEntity.ok(problem);
    }

    @PostMapping
    public ResponseEntity<ProblemResponse> createProblem(@Valid @RequestBody ProblemRequest request) {
        ProblemResponse created = problemService.createProblem(request);
        return ResponseEntity.ok(created);
    }
}
