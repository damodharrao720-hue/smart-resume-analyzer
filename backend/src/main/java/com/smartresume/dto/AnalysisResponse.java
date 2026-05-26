package com.smartresume.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResponse {
    private Long analysisId;
    private Long resumeId;
    private Integer matchPercentage;
    private Integer atsScore;
    private List<String> missingSkills;
    private List<String> matchedSkills;
    private List<Suggestion> suggestions;
    private Map<String, Object> keywordAnalysis;
}
