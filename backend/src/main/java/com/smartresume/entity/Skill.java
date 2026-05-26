package com.smartresume.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "skill_database")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String skillName;

    @Enumerated(EnumType.STRING)
    private SkillCategory category;

    private String description;

    private Integer proficiencyLevel;  // 1-5 scale

    public enum SkillCategory {
        PROGRAMMING_LANGUAGE,
        FRAMEWORK,
        DATABASE,
        TOOL,
        SOFT_SKILL,
        CLOUD_PLATFORM,
        OTHER
    }
}
