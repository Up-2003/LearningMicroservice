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
public class RoutineGuide {
    private List<String> morningRoutine;
    private List<String> eveningRoutine;
    private List<String> makeupTips;
}
