package com.spacecoder.coding.service;

import com.spacecoder.coding.dto.*;
import com.spacecoder.coding.entity.*;
import com.spacecoder.coding.repository.ProblemRepository;
import com.spacecoder.coding.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ProblemService {

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Transactional(readOnly = true)
    public List<ProblemResponse> getAllProblems(Difficulty difficulty) {
        List<Problem> problems = (difficulty != null) 
                ? problemRepository.findByDifficulty(difficulty)
                : problemRepository.findAll();

        return problems.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProblemResponse getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found with id: " + id));
        return mapToResponse(problem);
    }

    @Transactional(readOnly = true)
    public ProblemResponse getProblemBySlug(String slug) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found with slug: " + slug));
        return mapToResponse(problem);
    }

    @Transactional
    public ProblemResponse createProblem(ProblemRequest request) {
        String slug = request.getTitle().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (problemRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Problem problem = new Problem();
        problem.setTitle(request.getTitle());
        problem.setSlug(slug);
        problem.setDescription(request.getDescription());
        problem.setDifficulty(request.getDifficulty());
        problem.setTimeLimitMs(request.getTimeLimitMs());
        problem.setMemoryLimitKb(request.getMemoryLimitKb());
        problem.setConstraints(request.getConstraints());
        problem.setInputFormat(request.getInputFormat());
        problem.setOutputFormat(request.getOutputFormat());
        problem.setCreatedBy(request.getCreatedBy() != null ? request.getCreatedBy() : 1L);

        Problem savedProblem = problemRepository.save(problem);

        if (request.getTestCases() != null) {
            for (TestCaseDto tcDto : request.getTestCases()) {
                TestCase testCase = new TestCase(
                        savedProblem,
                        tcDto.getInputData(),
                        tcDto.getExpectedOutput(),
                        tcDto.isSample(),
                        tcDto.getExplanation()
                );
                testCaseRepository.save(testCase);
            }
        }

        return mapToResponse(savedProblem);
    }

    private ProblemResponse mapToResponse(Problem problem) {
        ProblemResponse res = new ProblemResponse();
        res.setId(problem.getId());
        res.setTitle(problem.getTitle());
        res.setSlug(problem.getSlug());
        res.setDescription(problem.getDescription());
        res.setDifficulty(problem.getDifficulty());
        res.setTimeLimitMs(problem.getTimeLimitMs());
        res.setMemoryLimitKb(problem.getMemoryLimitKb());
        res.setConstraints(problem.getConstraints());
        res.setInputFormat(problem.getInputFormat());
        res.setOutputFormat(problem.getOutputFormat());
        res.setCreatedAt(problem.getCreatedAt());

        // Security rule: Only expose sample test cases publicly! Private evaluation cases are hidden.
        List<TestCase> sampleCases = testCaseRepository.findByProblemAndIsSample(problem, true);
        res.setSampleTestCases(sampleCases.stream().map(tc -> new TestCaseDto(
                tc.getId(),
                tc.getInputData(),
                tc.getExpectedOutput(),
                tc.isSample(),
                tc.getExplanation()
        )).collect(Collectors.toList()));

        return res;
    }
}
