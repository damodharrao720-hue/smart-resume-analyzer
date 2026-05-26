package com.smartresume.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartresume.dto.*;
import com.smartresume.entity.Resume;
import com.smartresume.entity.ResumeAnalysis;
import com.smartresume.entity.User;
import com.smartresume.repository.ResumeAnalysisRepository;
import com.smartresume.repository.ResumeRepository;
import com.smartresume.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResumeAnalysisService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private ResumeAnalysisRepository analysisRepository;

    @Autowired
    private FileExtractionUtil fileExtractionUtil;

    @Autowired
    private TextProcessingUtil textProcessingUtil;

    @Autowired
    private SkillExtractionUtil skillExtractionUtil;

    @Autowired
    private ATSScoreCalculator atsScoreCalculator;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public ResumeUploadResponse uploadResume(MultipartFile file, User user) throws IOException {
        // Extract text from file
        String extractedText = fileExtractionUtil.extractText(file);
        String fileType = fileExtractionUtil.getFileType(file);

        // Extract basic information
        String name = textProcessingUtil.extractName(extractedText);
        String email = textProcessingUtil.extractEmail(extractedText);
        String phone = textProcessingUtil.extractPhone(extractedText);

        // Extract sections
        Set<String> skills = skillExtractionUtil.extractSkills(extractedText);
        List<String> education = textProcessingUtil.extractEducationSections(extractedText);
        List<String> experience = textProcessingUtil.extractExperienceSections(extractedText);

        // Save resume
        Resume resume = Resume.builder()
                .user(user)
                .fileName(file.getOriginalFilename())
                .fileType(fileType)
                .rawText(extractedText)
                .name(name)
                .skills(objectMapper.writeValueAsString(skills))
                .education(objectMapper.writeValueAsString(education))
                .experience(objectMapper.writeValueAsString(experience))
                .contact(objectMapper.writeValueAsString(Map.of(
                        "email", email,
                        "phone", phone
                )))
                .build();

        resume = resumeRepository.save(resume);

        // Build response
        return ResumeUploadResponse.builder()
                .resumeId(resume.getId())
                .fileName(file.getOriginalFilename())
                .extractedName(name)
                .extractedInfo(BasicResumeInfo.builder()
                        .name(name)
                        .email(email)
                        .phone(phone)
                        .skills(new ArrayList<>(skills))
                        .educationSummary(education)
                        .experienceSummary(experience)
                        .build())
                .message("Resume uploaded and processed successfully")
                .build();
    }

    @Transactional
    public AnalysisResponse analyzeResume(AnalysisRequest request, User user) {
        Resume resume = resumeRepository.findById(request.getResumeId())
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to resume");
        }

        // Extract skills from resume and job description
        Set<String> resumeSkills = skillExtractionUtil.extractSkills(resume.getRawText());
        Set<String> jobSkills = skillExtractionUtil.extractSkills(request.getJobDescription());

        // Calculate match percentage
        int matchPercentage = (int) skillExtractionUtil.calculateSkillMatchPercentage(resumeSkills, request.getJobDescription());

        // Calculate ATS score
        int atsScore = atsScoreCalculator.calculateATSScore(resume.getRawText(), request.getJobDescription());

        // Find missing and matched skills
        Set<String> missingSkills = skillExtractionUtil.findMissingSkills(resumeSkills, request.getJobDescription());
        Set<String> matchedSkills = skillExtractionUtil.findMatchingSkills(resumeSkills, request.getJobDescription());

        // Generate suggestions
        List<Suggestion> suggestions = generateSuggestions(resume.getRawText(), request.getJobDescription(), missingSkills, atsScore);

        // Extract keywords
        List<String> keywords = textProcessingUtil.extractKeywords(request.getJobDescription(), 15);

        // Save analysis
        String suggestionsJson = "[]";
        String keywordsJson = "[]";
        try {
            suggestionsJson = objectMapper.writeValueAsString(suggestions);
            keywordsJson = objectMapper.writeValueAsString(keywords);
        } catch (Exception e) {
            log.error("Error serializing suggestions/keywords", e);
        }

        ResumeAnalysis analysis = ResumeAnalysis.builder()
                .resume(resume)
                .jobDescription(request.getJobDescription())
                .matchPercentage(matchPercentage)
                .atsScore(atsScore)
                .suggestions(suggestionsJson)
                .extractedKeywords(keywordsJson)
                .build();

        analysis = analysisRepository.save(analysis);

        return AnalysisResponse.builder()
                .analysisId(analysis.getId())
                .resumeId(resume.getId())
                .matchPercentage(matchPercentage)
                .atsScore(atsScore)
                .missingSkills(new ArrayList<>(missingSkills))
                .matchedSkills(new ArrayList<>(matchedSkills))
                .suggestions(suggestions)
                .keywordAnalysis(Map.of(
                        "totalKeywords", keywords.size(),
                        "keywords", keywords,
                        "matchedKeywords", keywords.stream()
                                .filter(k -> resume.getRawText().toLowerCase().contains(k.toLowerCase()))
                                .collect(Collectors.toList())
                ))
                .build();
    }

    private List<Suggestion> generateSuggestions(String resumeText, String jobDescription, Set<String> missingSkills, int atsScore) {
        List<Suggestion> suggestions = new ArrayList<>();

        // Skill suggestions
        for (String skill : missingSkills.stream().limit(3).collect(Collectors.toList())) {
            suggestions.add(Suggestion.builder()
                    .category("skill")
                    .suggestion("Add " + skill + " to your skills section")
                    .priority(5)
                    .impact("High")
                    .build());
        }

        // Keyword suggestions
        List<String> keywordSuggestions = atsScoreCalculator.suggestKeywordImprovements(resumeText, jobDescription);
        for (String keyword : keywordSuggestions.stream().limit(2).collect(Collectors.toList())) {
            suggestions.add(Suggestion.builder()
                    .category("keyword")
                    .suggestion(keyword)
                    .priority(4)
                    .impact("Medium")
                    .build());
        }

        // Formatting suggestions
        if (atsScore < 70) {
            suggestions.add(Suggestion.builder()
                    .category("formatting")
                    .suggestion("Improve resume structure with clear section headers and bullet points")
                    .priority(4)
                    .impact("Medium")
                    .build());
        }

        // Structure suggestions
        if (!resumeText.toLowerCase().contains("achievement") && !resumeText.toLowerCase().contains("accomplished")) {
            suggestions.add(Suggestion.builder()
                    .category("content")
                    .suggestion("Add achievement-focused bullet points using action verbs")
                    .priority(3)
                    .impact("Medium")
                    .build());
        }

        return suggestions;
    }

    public List<ResumeHistoryItem> getUserResumeHistory(User user) {
        return resumeRepository.findByUserOrderByUploadedAtDesc(user)
                .stream()
                .map(resume -> {
                    Optional<ResumeAnalysis> latestAnalysis = analysisRepository.findByResumeOrderByAnalyzedAtDesc(resume);
                    return ResumeHistoryItem.builder()
                            .resumeId(resume.getId())
                            .fileName(resume.getFileName())
                            .extractedName(resume.getName())
                            .uploadedAt(resume.getUploadedAt().toString())
                            .latestAtsScore(latestAnalysis.map(ResumeAnalysis::getAtsScore).orElse(0))
                            .latestMatchPercentage(latestAnalysis.map(ResumeAnalysis::getMatchPercentage).orElse(0))
                            .build();
                })
                .collect(Collectors.toList());
    }

    public ResumeUploadResponse getResumeDetails(Long resumeId, User user) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to resume");
        }

        try {
            List<String> skills = objectMapper.readValue(resume.getSkills(), List.class);
            List<String> education = objectMapper.readValue(resume.getEducation(), List.class);
            List<String> experience = objectMapper.readValue(resume.getExperience(), List.class);

            return ResumeUploadResponse.builder()
                    .resumeId(resume.getId())
                    .fileName(resume.getFileName())
                    .extractedName(resume.getName())
                    .extractedInfo(BasicResumeInfo.builder()
                            .name(resume.getName())
                            .skills(skills)
                            .educationSummary(education)
                            .experienceSummary(experience)
                            .build())
                    .build();
        } catch (Exception e) {
            log.error("Error retrieving resume details", e);
            throw new RuntimeException("Error retrieving resume details");
        }
    }
}
