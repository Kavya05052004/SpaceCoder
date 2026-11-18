package com.spacecoder.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class AiExplanationRequest {

    @NotBlank(message = "Topic or code to explain is required")
    private String topicOrCode;

    private String language = "Java";

    public AiExplanationRequest() {}

    public String getTopicOrCode() { return topicOrCode; }
    public void setTopicOrCode(String topicOrCode) { this.topicOrCode = topicOrCode; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
