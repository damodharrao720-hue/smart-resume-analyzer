package com.smartresume.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Suggestion {
    private String category;  // skill, keyword, formatting, etc.
    private String suggestion;
    private Integer priority;  // 1-5
    private String impact;  // Low, Medium, High
}
