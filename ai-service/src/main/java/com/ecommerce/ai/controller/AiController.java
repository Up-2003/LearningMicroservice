package com.ecommerce.ai.controller;

import com.ecommerce.ai.dto.ApiResponse;
import com.ecommerce.ai.dto.ChatRequest;
import com.ecommerce.ai.dto.ChatResponse;
import com.ecommerce.ai.dto.SkinType;
import com.ecommerce.ai.service.AiAdvisorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AiController {

    private final AiAdvisorService aiAdvisorService;

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatResponse>> consult(@Valid @RequestBody ChatRequest request) {
        log.info("Received AI consultation chat request: {}", request);
        ChatResponse response = aiAdvisorService.consult(request);
        return ResponseEntity.ok(ApiResponse.success("AI consultation generated successfully", response));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<ApiResponse<ChatResponse>> getRecommendations(
            @RequestParam(required = false, defaultValue = "COMBINATION") String skinType) {
        try {
            SkinType type = SkinType.valueOf(skinType.toUpperCase());
            ChatResponse response = aiAdvisorService.getRecommendationsBySkinType(type);
            return ResponseEntity.ok(ApiResponse.success("Recommendations retrieved for skin type " + type, response));
        } catch (IllegalArgumentException e) {
            ChatResponse fallback = aiAdvisorService.getRecommendationsBySkinType(SkinType.COMBINATION);
            return ResponseEntity.ok(ApiResponse.success("Default combination recommendations returned", fallback));
        }
    }

    @GetMapping("/skin-types")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSkinTypeGuides() {
        Map<String, Object> guides = aiAdvisorService.getSkinTypeGuides();
        return ResponseEntity.ok(ApiResponse.success("Skin type guides retrieved successfully", guides));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("AI Service is running smoothly", "UP"));
    }
}
