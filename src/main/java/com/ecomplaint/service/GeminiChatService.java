package com.ecomplaint.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for communicating with the Google Gemini API.
 */
@Service
public class GeminiChatService {

    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Sends the user's message to the Gemini API and returns the model's reply text.
     *
     * @param userMessage the message from the user
     * @return chatbot reply text
     */
    @SuppressWarnings("unchecked")
    public String getChatbotResponse(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            throw new IllegalArgumentException("Message must not be empty");
        }

        if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
            throw new IllegalStateException("Gemini API key is not configured");
        }

        // System-style prompt to keep the bot focused on the E-Complaint Box domain
        String systemPrompt = """
                You are the AI assistant for a college E-Complaint Box web application.
                The system allows:
                - Students to register, log in, and submit complaints (optionally anonymous) to specific departments.
                - Students to track the status of their complaints and like existing complaints.
                - Heads of Department (HODs) to view and resolve complaints for their department by providing a resolution description.
                - The Principal to view analytics about complaints and resolutions across all departments.

                You must ONLY answer questions related to this E-Complaint Box system: how to use it, how to submit complaints,
                how to track status, roles of students/HODs/principal, login/registration issues, and interpretation of dashboard/analytics.

                If the user asks anything unrelated to the E-Complaint Box system (for example, general knowledge, other topics,
                programming help, etc.), respond exactly with:
                "I'm sorry, I can only help with questions about the E-Complaint Box system."

                Keep answers concise, clear, and step-by-step where helpful.
                """;

        String finalPrompt = systemPrompt + "\n\nUser question:\n" + userMessage.trim();

        // Build Gemini request body according to the REST API format
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", finalPrompt);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(textPart));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(content));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        String url = UriComponentsBuilder
                .fromHttpUrl(GEMINI_API_URL)
                .queryParam("key", geminiApiKey)
                .toUriString();

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            Map<String, Object> body = response.getBody();
            if (body == null) {
                throw new RuntimeException("Empty response from Gemini API");
            }

            // Parse: candidates[0].content.parts[0].text
            Object candidatesObj = body.get("candidates");
            if (!(candidatesObj instanceof List<?> candidates) || candidates.isEmpty()) {
                throw new RuntimeException("No candidates returned from Gemini API");
            }

            Object firstCandidateObj = candidates.get(0);
            if (!(firstCandidateObj instanceof Map<?, ?> firstCandidate)) {
                throw new RuntimeException("Unexpected Gemini response format (candidate)");
            }

            Object contentObj = firstCandidate.get("content");
            if (!(contentObj instanceof Map<?, ?> contentMap)) {
                throw new RuntimeException("Unexpected Gemini response format (content)");
            }

            Object partsObj = contentMap.get("parts");
            if (!(partsObj instanceof List<?> parts) || parts.isEmpty()) {
                throw new RuntimeException("No parts in Gemini response content");
            }

            Object firstPartObj = parts.get(0);
            if (!(firstPartObj instanceof Map<?, ?> firstPart)) {
                throw new RuntimeException("Unexpected Gemini response format (part)");
            }

            Object textObj = firstPart.get("text");
            if (!(textObj instanceof String)) {
                throw new RuntimeException("No text field in Gemini response part");
            }

            String reply = ((String) textObj).trim();
            if (reply.isEmpty()) {
                throw new RuntimeException("Empty text in Gemini response");
            }
            return reply;
        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            // Typically covers invalid API key, quota issues, bad requests, etc.
            throw new RuntimeException("Gemini API error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            throw new RuntimeException("Failed to call Gemini API", ex);
        }
    }
}


