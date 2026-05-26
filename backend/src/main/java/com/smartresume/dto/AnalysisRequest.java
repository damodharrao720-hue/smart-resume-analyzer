package com.smartresume.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisRequest {
    private Long resumeId;
    private String jobDescription;
}
