package com.spacecoder.coding.dto;

import com.spacecoder.coding.entity.Difficulty;
import java.time.LocalDateTime;
import java.util.List;

public class ProblemResponse {
    private Long id;
    private String title;
    private String slug;
    private String description;
    private Difficulty difficulty;
    private Integer timeLimitMs;
    private Integer memoryLimitKb;
    private String constraints;
    private String inputFormat;
    private String outputFormat;
    private List<TestCaseDto> sampleTestCases;
    private LocalDateTime createdAt;

    public ProblemResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

    public Integer getTimeLimitMs() { return timeLimitMs; }
    public void setTimeLimitMs(Integer timeLimitMs) { this.timeLimitMs = timeLimitMs; }

    public Integer getMemoryLimitKb() { return memoryLimitKb; }
    public void setMemoryLimitKb(Integer memoryLimitKb) { this.memoryLimitKb = memoryLimitKb; }

    public String getConstraints() { return constraints; }
    public void setConstraints(String constraints) { this.constraints = constraints; }

    public String getInputFormat() { return inputFormat; }
    public void setInputFormat(String inputFormat) { this.inputFormat = inputFormat; }

    public String getOutputFormat() { return outputFormat; }
    public void setOutputFormat(String outputFormat) { this.outputFormat = outputFormat; }

    public List<TestCaseDto> getSampleTestCases() { return sampleTestCases; }
    public void setSampleTestCases(List<TestCaseDto> sampleTestCases) { this.sampleTestCases = sampleTestCases; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
