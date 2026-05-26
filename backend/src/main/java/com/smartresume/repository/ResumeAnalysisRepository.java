package com.smartresume.repository;

import com.smartresume.entity.ResumeAnalysis;
import com.smartresume.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    Optional<ResumeAnalysis> findByResumeOrderByAnalyzedAtDesc(Resume resume);
    List<ResumeAnalysis> findByResumeOrderByAnalyzedAtDesc(Resume resume, org.springframework.data.domain.Pageable pageable);
}
