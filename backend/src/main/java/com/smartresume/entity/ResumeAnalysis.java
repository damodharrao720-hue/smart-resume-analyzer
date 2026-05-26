package com.smartresume.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analyses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(columnDefinition = "LONGTEXT")
    private String jobDescription;

    private Integer matchPercentage;

    private Integer atsScore;

    @Column(columnDefinition = "LONGTEXT")
    private String suggestions;  // JSON format

    @Column(columnDefinition = "LONGTEXT")
    private String extractedKeywords;  // JSON format

    @Column(nullable = false, updatable = false)
    private LocalDateTime analyzedAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        analyzedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
