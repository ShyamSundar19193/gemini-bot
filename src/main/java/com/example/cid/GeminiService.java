package com.example.cid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final String GEMINI_API_URL_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    @Value("${gemini.model:gemini-1.5-flash}")
    private String modelName;

    @Value("${gemini.api.key:}")
    private String apiKeyFromConfig;

    private final RestTemplate restTemplate = new RestTemplate();

    public String generateReply(String userMessage) {
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return "Gemini API key is not configured. Set it in application properties or GEMINI_API_KEY environment variable.";
        }

        String url = String.format(GEMINI_API_URL_TEMPLATE, modelName, apiKey);

        Map<String, Object> payload = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", userMessage)
                                )
                        )
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );

            Map<String, Object> body = responseEntity.getBody();
            if (body == null) {
                return "No response from Gemini.";
            }

            // Extract the first candidate's first text part
            List<Map<String, Object>> candidates =
                    (List<Map<String, Object>>) body.getOrDefault("candidates", Collections.emptyList());
            if (candidates.isEmpty()) {
                return "Gemini returned no candidates.";
            }

            Map<String, Object> firstCandidate = candidates.get(0);
            Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
            if (content == null) {
                return "Gemini response had no content.";
            }

            List<Map<String, Object>> parts =
                    (List<Map<String, Object>>) content.getOrDefault("parts", Collections.emptyList());
            if (parts.isEmpty()) {
                return "Gemini response had no parts.";
            }

            Object text = parts.get(0).get("text");
            return text != null ? text.toString() : "Gemini response text was empty.";

        } catch (Exception ex) {
            return "Error calling Gemini: " + ex.getMessage();
        }
    }

    private String resolveApiKey() {
        if (apiKeyFromConfig != null && !apiKeyFromConfig.isBlank()) {
            return apiKeyFromConfig.trim();
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        return null;
    }
}

