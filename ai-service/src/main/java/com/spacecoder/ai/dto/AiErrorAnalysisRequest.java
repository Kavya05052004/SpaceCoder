package com.spacecoder.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class AiErrorAnalysisRequest {

    @NotBlank(message = "Error message is required")
    private String errorMessage;

    @NotBlank(message = "Source code is required")
    private String sourceCode;

    private String language = "Java";

    public AiErrorAnalysisRequest() {}

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
