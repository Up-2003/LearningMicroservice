package com.ecommerce.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    private String reply;
    private SkinType detectedSkinType;
    private RoutineGuide routineGuide;
    private List<RecommendedProductDto> recommendedProducts;
    private List<String> lifestyleTips;
}
