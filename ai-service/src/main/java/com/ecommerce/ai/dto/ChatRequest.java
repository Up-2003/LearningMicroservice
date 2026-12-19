package com.ecommerce.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    @NotBlank(message = "Message cannot be empty")
    private String message;

    private SkinType skinType;

    private List<String> concerns;

    private String makeupPreference; // "matte", "dewy", "natural", "full_coverage"

    private String conversationId;
}
