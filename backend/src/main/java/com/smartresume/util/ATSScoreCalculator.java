package com.smartresume.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class ATSScoreCalculator {

    private static final Map<String, Integer> KEYWORD_WEIGHTS = Map.ofEntries(
            Map.entry("java", 10),
            Map.entry("spring boot", 12),
            Map.entry("react", 10),
            Map.entry("aws", 11),
            Map.entry("docker", 9),
            Map.entry("kubernetes", 10),
            Map.entry("microservices", 11),
            Map.entry("ci/cd", 10),
            Map.entry("agile", 8),
            Map.entry("scrum", 8),
            Map.entry("leadership", 9),
            Map.entry("communication", 7)
    );

    public int calculateATSScore(String resumeText, String jobDescription) {
        int score = 0;

        // 1. Keyword Optimization (max 40 points)
        int keywordScore = calculateKeywordScore(resumeText, jobDescription);
        score += Math.min(keywordScore, 40);

        // 2. Formatting (max 20 points)
        int formattingScore = calculateFormattingScore(resumeText);
        score += Math.min(formattingScore, 20);

        // 3. Structure/Content (max 30 points)
        int structureScore = calculateStructureScore(resumeText);
        score += Math.min(structureScore, 30);

        // 4. Relevance (max 10 points)
        int relevanceScore = calculateRelevanceScore(resumeText, jobDescription);
        score += Math.min(relevanceScore, 10);

        return Math.min(score, 100);
    }

    private int calculateKeywordScore(String resumeText, String jobDescription) {
        String lowerResume = resumeText.toLowerCase();
        String lowerJobDesc = jobDescription.toLowerCase();

        Set<String> jobKeywords = extractKeywords(lowerJobDesc);
        int matchedKeywords = 0;
        int score = 0;

        for (String keyword : jobKeywords) {
            if (lowerResume.contains(keyword)) {
                matchedKeywords++;
                score += KEYWORD_WEIGHTS.getOrDefault(keyword, 5);
            }
        }

        return (matchedKeywords > 0) ? Math.max(score / Math.max(jobKeywords.size(), 1), 1) : 0;
    }

    private int calculateFormattingScore(String resumeText) {
        int score = 0;

        // Check for clear sections
        if (containsSection(resumeText, "education|degree|university|college")) score += 3;
        if (containsSection(resumeText, "experience|employment|work history")) score += 3;
        if (containsSection(resumeText, "skill|competenc|technical")) score += 3;
        if (containsSection(resumeText, "contact|email|phone|linkedin")) score += 3;

        // Check for good structure (not too much, not too little text)
        int wordCount = resumeText.split("\\s+").length;
        if (wordCount >= 200 && wordCount <= 1000) {
            score += 4;
        } else if (wordCount >= 150 && wordCount <= 250) {
            score += 2;
        }

        // Check for bullet points or structured text
        if (resumeText.contains("\u2022") || resumeText.contains("-") || resumeText.contains("•")) {
            score += 4;
        }

        return Math.min(score, 20);
    }

    private int calculateStructureScore(String resumeText) {
        int score = 0;

        // Check for key components
        if (containsSection(resumeText, "experience|employment|, [0-9]{4}-[0-9]{4}")) score += 7;
        if (containsSection(resumeText, "education|degree|bachelor|master")) score += 6;
        if (containsSection(resumeText, "skill|competenc|proficien")) score += 6;
        if (containsSection(resumeText, "project|achievement|accomplishment")) score += 5;
        if (containsSection(resumeText, "email|phone|address|linkedin")) score += 6;

        // Bonus for length indicating completeness
        int wordCount = resumeText.split("\\s+").length;
        if (wordCount >= 400) score += 4;

        return Math.min(score, 30);
    }

    private int calculateRelevanceScore(String resumeText, String jobDescription) {
        String lowerResume = resumeText.toLowerCase();
        String lowerJobDesc = jobDescription.toLowerCase();

        // Extract action verbs that show accomplishment
        String[] actionVerbs = {"developed", "implemented", "designed", "created", "built", "led", "managed", "improved", "optimized", "achieved"};
        int verbCount = 0;

        for (String verb : actionVerbs) {
            if (lowerResume.contains(verb)) {
                verbCount++;
            }
        }

        // Calculate relevance based on common terms
        int commonTerms = 0;
        String[] jobTokens = lowerJobDesc.split("\\s+");
        for (String token : jobTokens) {
            if (token.length() > 4 && lowerResume.contains(token)) {
                commonTerms++;
            }
        }

        return Math.min((verbCount / 10) + (commonTerms / 20), 10);
    }

    private boolean containsSection(String text, String pattern) {
        return text.toLowerCase().matches("(?i).*" + pattern + ".*");
    }

    private Set<String> extractKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        String[] words = text.split("[\\s\\p{Punct}]+");

        for (String word : words) {
            if (word.length() > 3) {
                keywords.add(word.toLowerCase());
            }
        }

        return keywords;
    }

    public List<String> suggestKeywordImprovements(String resumeText, String jobDescription) {
        List<String> suggestions = new ArrayList<>();
        String lowerResume = resumeText.toLowerCase();
        String lowerJobDesc = jobDescription.toLowerCase();

        Set<String> jobKeywords = extractKeywords(lowerJobDesc);

        for (String keyword : jobKeywords) {
            if (!lowerResume.contains(keyword) && keyword.length() > 3) {
                suggestions.add("Add '" + keyword + "' to improve relevance");
            }
        }

        return suggestions.stream().limit(5).toList();
    }
}
