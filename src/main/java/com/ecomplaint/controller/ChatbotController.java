package com.ecomplaint.controller;

import com.ecomplaint.dto.ApiResponse;
import com.ecomplaint.service.GeminiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller exposing the chatbot endpoint backed by Google Gemini.
 */
@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {

    @Autowired
    private GeminiChatService geminiChatService;

    /**
     * Accepts a user message and returns the chatbot's reply text.
     *
     * Request body:
     * { "message": "How do I submit a complaint?" }
     *
     * Response (ApiResponse.data contains just the reply text):
     * { "success": true, "message": "Chatbot response generated successfully", "data": "..." }
     */
    @PostMapping("/ask")
    public ResponseEntity<ApiResponse> askChatbot(@RequestBody Map<String, String> requestBody) {
        try {
            if (requestBody == null || !requestBody.containsKey("message")) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Request body must contain a 'message' field"));
            }

            String message = requestBody.get("message");
            if (message == null || message.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Message must not be empty"));
            }

            String reply = geminiChatService.getChatbotResponse(message);
            // Return only the reply text as data
            return ResponseEntity.ok(
                    new ApiResponse(true, "Chatbot response generated successfully", reply)
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalStateException ex) {
            // Typically configuration issues such as missing API key
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Chatbot configuration error: " + ex.getMessage()));
        } catch (RuntimeException ex) {
            // Catch-all for Gemini API failures and unexpected issues
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to get response from chatbot. Please try again later."));
        }
    }
}


