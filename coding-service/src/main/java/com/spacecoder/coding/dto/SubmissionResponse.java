package com.spacecoder.coding.dto;

import com.spacecoder.coding.entity.SubmissionStatus;
import java.time.LocalDateTime;
import java.util.List;

public class SubmissionResponse {
    private Long id;
    private Long problemId;
    private Long userId;
    private String languageName;
    private SubmissionStatus status;
    private Double score;
    private Integer totalTestCases;
    private Integer passedTestCases;
    private Integer executionTimeMs;
    private Integer memoryKb;
    private LocalDateTime submittedAt;
    private List<SubmissionResultDto> testCaseResults;

    public static class SubmissionResultDto {
        private Long testCaseId;
        private SubmissionStatus status;
        private String actualOutput;

        public SubmissionResultDto() {}
        public SubmissionResultDto(Long testCaseId, SubmissionStatus status, String actualOutput) {
            this.testCaseId = testCaseId;
            this.status = status;
            this.actualOutput = actualOutput;
        }

        public Long getTestCaseId() { return testCaseId; }
        public void setTestCaseId(Long testCaseId) { this.testCaseId = testCaseId; }

        public SubmissionStatus getStatus() { return status; }
        public void setStatus(SubmissionStatus status) { this.status = status; }

        public String getActualOutput() { return actualOutput; }
        public void setActualOutput(String actualOutput) { this.actualOutput = actualOutput; }
    }

    public SubmissionResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProblemId() { return problemId; }
    public void setProblemId(Long problemId) { this.problemId = problemId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getLanguageName() { return languageName; }
    public void setLanguageName(String languageName) { this.languageName = languageName; }

    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Integer getTotalTestCases() { return totalTestCases; }
    public void setTotalTestCases(Integer totalTestCases) { this.totalTestCases = totalTestCases; }

    public Integer getPassedTestCases() { return passedTestCases; }
    public void setPassedTestCases(Integer passedTestCases) { this.passedTestCases = passedTestCases; }

    public Integer getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Integer executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public Integer getMemoryKb() { return memoryKb; }
    public void setMemoryKb(Integer memoryKb) { this.memoryKb = memoryKb; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public List<SubmissionResultDto> getTestCaseResults() { return testCaseResults; }
    public void setTestCaseResults(List<SubmissionResultDto> testCaseResults) { this.testCaseResults = testCaseResults; }
}
