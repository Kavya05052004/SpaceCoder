package com.spacecoder.ai.dto;

import java.util.List;

public class AiResponse {

    private String response;
    private List<String> suggestions;
    private String confidence;

    public AiResponse() {}

    public AiResponse(String response, List<String> suggestions) {
        this.response = response;
        this.suggestions = suggestions;
        this.confidence = "HIGH";
    }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }

    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }
}
