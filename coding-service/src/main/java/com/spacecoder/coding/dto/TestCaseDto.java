package com.spacecoder.coding.dto;

public class TestCaseDto {
    private Long id;
    private String inputData;
    private String expectedOutput;
    private boolean isSample;
    private String explanation;

    public TestCaseDto() {}

    public TestCaseDto(Long id, String inputData, String expectedOutput, boolean isSample, String explanation) {
        this.id = id;
        this.inputData = inputData;
        this.expectedOutput = expectedOutput;
        this.isSample = isSample;
        this.explanation = explanation;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }

    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }

    public boolean isSample() { return isSample; }
    public void setSample(boolean sample) { isSample = sample; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
