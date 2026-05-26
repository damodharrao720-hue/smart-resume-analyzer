package com.smartresume.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeUploadResponse {
    private Long resumeId;
    private String fileName;
    private String extractedName;
    private BasicResumeInfo extractedInfo;
    private String message;
}
