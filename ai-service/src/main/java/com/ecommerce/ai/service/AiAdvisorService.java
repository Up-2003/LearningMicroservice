package com.ecommerce.ai.service;

import com.ecommerce.ai.dto.ChatRequest;
import com.ecommerce.ai.dto.ChatResponse;
import com.ecommerce.ai.dto.SkinType;

import java.util.Map;

public interface AiAdvisorService {

    ChatResponse consult(ChatRequest request);

    ChatResponse getRecommendationsBySkinType(SkinType skinType);

    Map<String, Object> getSkinTypeGuides();
}
