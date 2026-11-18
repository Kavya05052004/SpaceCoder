package com.spacecoder.coding.service;

import com.spacecoder.coding.dto.*;
import com.spacecoder.coding.entity.*;
import com.spacecoder.coding.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private SubmissionResultRepository submissionResultRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private Judge0Service judge0Service;

    @Transactional
    public SubmissionResponse submitSolution(SubmissionRequest request) {
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new IllegalArgumentException("Problem not found with id: " + request.getProblemId()));

        List<TestCase> allTestCases = testCaseRepository.findByProblem(problem);
        if (allTestCases.isEmpty()) {
            throw new IllegalStateException("Problem has no test cases configured for evaluation.");
        }

        Submission submission = new Submission();
        submission.setProblem(problem);
        submission.setUserId(request.getUserId());
        submission.setLanguageId(request.getLanguageId());
        submission.setLanguageName(request.getLanguageName());
        submission.setSourceCode(request.getSourceCode());
        submission.setStatus(SubmissionStatus.PENDING);
        submission = submissionRepository.save(submission);

        int passedCount = 0;
        int totalExecutionTime = 0;
        int maxMemory = 0;
        SubmissionStatus overallStatus = SubmissionStatus.ACCEPTED;
        List<SubmissionResponse.SubmissionResultDto> resultDtos = new ArrayList<>();

        for (TestCase tc : allTestCases) {
            CodeExecutionRequest execReq = new CodeExecutionRequest();
            execReq.setSourceCode(request.getSourceCode());
            execReq.setLanguageId(request.getLanguageId());
            execReq.setStdin(tc.getInputData());

            CodeExecutionResponse execRes = judge0Service.executeCode(execReq);

            totalExecutionTime += (int) (execRes.getTime() * 1000);
            maxMemory = Math.max(maxMemory, execRes.getMemory());

            SubmissionStatus caseStatus;
            String actualOutput = execRes.getStdout() != null ? execRes.getStdout().trim() : "";
            String expected = tc.getExpectedOutput() != null ? tc.getExpectedOutput().trim() : "";

            if (execRes.getStatusId() != null && execRes.getStatusId() == 6) {
                caseStatus = SubmissionStatus.COMPILATION_ERROR;
                overallStatus = SubmissionStatus.COMPILATION_ERROR;
            } else if (actualOutput.equals(expected)) {
                caseStatus = SubmissionStatus.ACCEPTED;
                passedCount++;
            } else {
                caseStatus = SubmissionStatus.WRONG_ANSWER;
                if (overallStatus == SubmissionStatus.ACCEPTED) {
                    overallStatus = SubmissionStatus.WRONG_ANSWER;
                }
            }

            SubmissionResult result = new SubmissionResult();
            result.setSubmission(submission);
            result.setTestCaseId(tc.getId());
            result.setStatus(caseStatus);
            result.setActualOutput(actualOutput);
            result.setExecutionTimeMs((int) (execRes.getTime() * 1000));
            result.setMemoryKb(execRes.getMemory());
            submissionResultRepository.save(result);

            resultDtos.add(new SubmissionResponse.SubmissionResultDto(tc.getId(), caseStatus, actualOutput));
        }

        double score = ((double) passedCount / allTestCases.size()) * 100.0;
        submission.setStatus(overallStatus);
        submission.setScore(score);
        submission.setExecutionTimeMs(totalExecutionTime);
        submission.setMemoryKb(maxMemory);
        submissionRepository.save(submission);

        SubmissionResponse response = new SubmissionResponse();
        response.setId(submission.getId());
        response.setProblemId(problem.getId());
        response.setUserId(submission.getUserId());
        response.setLanguageName(submission.getLanguageName());
        response.setStatus(submission.getStatus());
        response.setScore(submission.getScore());
        response.setTotalTestCases(allTestCases.size());
        response.setPassedTestCases(passedCount);
        response.setExecutionTimeMs(submission.getExecutionTimeMs());
        response.setMemoryKb(submission.getMemoryKb());
        response.setSubmittedAt(submission.getSubmittedAt());
        response.setTestCaseResults(resultDtos);

        return response;
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getUserSubmissions(Long userId) {
        return submissionRepository.findByUserId(userId).stream().map(s -> {
            SubmissionResponse res = new SubmissionResponse();
            res.setId(s.getId());
            res.setProblemId(s.getProblem().getId());
            res.setUserId(s.getUserId());
            res.setLanguageName(s.getLanguageName());
            res.setStatus(s.getStatus());
            res.setScore(s.getScore());
            res.setExecutionTimeMs(s.getExecutionTimeMs());
            res.setMemoryKb(s.getMemoryKb());
            res.setSubmittedAt(s.getSubmittedAt());
            return res;
        }).collect(Collectors.toList());
    }
}
