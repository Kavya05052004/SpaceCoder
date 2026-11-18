package com.spacecoder.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spacecoder.ai.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${spacecoder.ai.api-key:mock}")
    private String apiKey;

    @Value("${spacecoder.ai.model:gemini-1.5-flash}")
    private String modelName;

    public AiResponse generateHint(AiHintRequest request) {
        String prompt = "You are Space Coder AI Mentor. Provide a progressive hint for the following problem without writing the final code solution:\n"
                + "Problem: " + request.getProblemDescription() + "\n"
                + (request.getUserCode() != null ? "User's Current Code:\n" + request.getUserCode() + "\n" : "")
                + "Hint Level Requested: " + request.getHintLevel() + "/3.";

        String llmResult = callLlm(prompt);
        if (llmResult != null) {
            return new AiResponse(llmResult, List.of("Consider edge cases like empty inputs or bounds", "Check time complexity"));
        }

        // Contextual Fallback Mentor Advice
        String defaultHint;
        if (request.getHintLevel() == 1) {
            defaultHint = "💡 Hint 1: What data structure provides O(1) lookup time when searching for elements you have already seen? Think about HashMaps or Sets.";
        } else if (request.getHintLevel() == 2) {
            defaultHint = "💡 Hint 2: As you iterate through the input elements, store the complement (target - current_value) in a map. If the complement is already in the map, you found your answer!";
        } else {
            defaultHint = "💡 Hint 3 (Pseudo-code approach):\n1. Initialize an empty map `seen`.\n2. Loop `i` from 0 to n-1: calculate `diff = target - nums[i]`.\n3. If `diff` exists in `seen`, return `[seen.get(diff), i]`.\n4. Else `seen.put(nums[i], i)`.";
        }

        return new AiResponse(defaultHint, List.of("Double-check 0-indexed bounds", "Consider duplicate values in input array"));
    }

    public AiResponse explainTopicOrCode(AiExplanationRequest request) {
        String prompt = "Explain the following " + request.getLanguage() + " code or concept simply and pedagogically:\n"
                + request.getTopicOrCode();

        String llmResult = callLlm(prompt);
        if (llmResult != null) {
            return new AiResponse(llmResult, List.of("Review Big-O time complexity", "Practice related problems"));
        }

        String explanation = "📘 Concept Explanation (" + request.getLanguage() + "):\n\n"
                + "The provided code/concept utilizes standard " + request.getLanguage() + " idioms.\n"
                + "Key takeaways:\n"
                + "1. Ensure objects or collections are checked for null or empty states before access.\n"
                + "2. Memory footprint depends on whether data structures are allocated dynamically.\n"
                + "3. Prefer immutable structures where state does not need modification.";

        return new AiResponse(explanation, List.of("Check official language docs", "Write unit tests for edge cases"));
    }

    public AiResponse analyzeError(AiErrorAnalysisRequest request) {
        String prompt = "Diagnose the following " + request.getLanguage() + " error and explain how to fix it without giving the full code:\n"
                + "Error: " + request.getErrorMessage() + "\n"
                + "Code:\n" + request.getSourceCode();

        String llmResult = callLlm(prompt);
        if (llmResult != null) {
            return new AiResponse(llmResult, List.of("Verify line number in stack trace", "Check variable initialization"));
        }

        String diagnosis = "🔍 Error Diagnostics:\n\n"
                + "Reported Issue: `" + request.getErrorMessage() + "`\n\n"
                + "Common Causes:\n"
                + "1. IndexOutOfBounds: accessing an array or string index >= its length.\n"
                + "2. Missing Return Statement: Ensure all execution paths return a valid type.\n"
                + "3. Type Mismatch: Check implicit casting between integers and floats.\n\n"
                + "Recommended Action: Check the exact line referenced in the error message and log intermediate values before that line.";

        return new AiResponse(diagnosis, List.of("Use print statements for debugging", "Check loop termination conditions"));
    }

    private String callLlm(String prompt) {
        if ("mock".equalsIgnoreCase(apiKey) || apiKey.isBlank()) {
            return null;
        }

        try {
            // Google Gemini API call
            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent?key=" + apiKey;
            Map<String, Object> contentMap = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    )
            );
            String body = objectMapper.writeValueAsString(contentMap);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(res.body());
                return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
            }
        } catch (Exception e) {
            logger.warn("External LLM API call failed ({}), falling back to internal heuristics.", e.getMessage());
        }
        return null;
    }
}
