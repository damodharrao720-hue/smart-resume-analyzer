package com.smartresume.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeHistoryItem {
    private Long resumeId;
    private String fileName;
    private String extractedName;
    private String uploadedAt;
    private Integer latestAtsScore;
    private Integer latestMatchPercentage;
}
