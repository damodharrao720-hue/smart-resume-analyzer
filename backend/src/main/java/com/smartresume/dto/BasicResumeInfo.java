package com.smartresume.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicResumeInfo {
    private String name;
    private String email;
    private String phone;
    private List<String> skills;
    private List<String> educationSummary;
    private List<String> experienceSummary;
}
