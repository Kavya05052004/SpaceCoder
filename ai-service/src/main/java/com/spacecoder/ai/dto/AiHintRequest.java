package com.spacecoder.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class AiHintRequest {

    @NotBlank(message = "Problem description is required")
    private String problemDescription;

    private String userCode;

    private Integer hintLevel = 1; // 1 = slight hint, 2 = conceptual approach, 3 = pseudo-code guidance

    public AiHintRequest() {}

    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }

    public String getUserCode() { return userCode; }
    public void setUserCode(String userCode) { this.userCode = userCode; }

    public Integer getHintLevel() { return hintLevel; }
    public void setHintLevel(Integer hintLevel) { this.hintLevel = hintLevel; }
}
