package com.smartresume.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TextProcessingUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\b(?:\\+?1[-.]?)?\\(?([0-9]{3})\\)?[-.]?([0-9]{3})[-.]?([0-9]{4})\\b");
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s]+");

    private static final Set<String> EDUCATION_KEYWORDS = Set.of(
            "bachelor", "master", "phd", "diploma", "degree", "university",
            "college", "institute", "school", "certification", "certified",
            "b.s.", "b.a.", "m.s.", "m.a.", "b.tech", "m.tech"
    );

    private static final Set<String> EXPERIENCE_KEYWORDS = Set.of(
            "engineer", "developer", "manager", "analyst", "architect",
            "consultant", "specialist", "coordinator", "lead", "senior",
            "junior", "associate", "director", "executive", "officer"
    );

    public String extractEmail(String text) {
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return "";
    }

    public String extractPhone(String text) {
        Matcher matcher = PHONE_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return "";
    }

    public List<String> extractUrls(String text) {
        List<String> urls = new ArrayList<>();
        Matcher matcher = URL_PATTERN.matcher(text);
        while (matcher.find()) {
            urls.add(matcher.group());
        }
        return urls;
    }

    public List<String> extractEducationSections(String text) {
        List<String> sections = new ArrayList<>();
        String[] lines = text.split("\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].toLowerCase();
            if (EDUCATION_KEYWORDS.stream().anyMatch(line::contains)) {
                // Collect context around education keywords
                StringBuilder section = new StringBuilder(lines[i]);
                for (int j = i + 1; j < Math.min(i + 5, lines.length); j++) {
                    section.append("\n").append(lines[j]);
                }
                sections.add(section.toString());
                i += 4;
            }
        }
        return sections;
    }

    public List<String> extractExperienceSections(String text) {
        List<String> sections = new ArrayList<>();
        String[] lines = text.split("\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].toLowerCase();
            if (EXPERIENCE_KEYWORDS.stream().anyMatch(line::contains)) {
                StringBuilder section = new StringBuilder(lines[i]);
                for (int j = i + 1; j < Math.min(i + 6, lines.length); j++) {
                    section.append("\n").append(lines[j]);
                }
                sections.add(section.toString());
                i += 5;
            }
        }
        return sections;
    }

    public String extractName(String text) {
        String[] lines = text.split("\n");
        // Typically, name is in the first few lines
        for (int i = 0; i < Math.min(3, lines.length); i++) {
            String line = lines[i].trim();
            if (!line.isEmpty() && !line.matches(".*@.*") && !line.matches(".*\\d{3}.*")) {
                return line;
            }
        }
        return "";
    }

    public List<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase().split("[\\s\\p{Punct}]+"))
                .filter(token -> !token.isEmpty() && token.length() > 1)
                .collect(Collectors.toList());
    }

    public String cleanText(String text) {
        return text.replaceAll("[^a-zA-Z0-9\\s.+,#-]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public List<String> extractKeywords(String text, int maxKeywords) {
        String cleaned = cleanText(text);
        List<String> tokens = tokenize(cleaned);

        // Calculate word frequencies
        Map<String, Integer> wordFreq = new HashMap<>();
        for (String token : tokens) {
            if (token.length() > 2) {
                wordFreq.put(token, wordFreq.getOrDefault(token, 0) + 1);
            }
        }

        // Get top keywords by frequency
        return wordFreq.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(maxKeywords)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public double calculateSimilarity(String text1, String text2) {
        List<String> tokens1 = tokenize(text1);
        List<String> tokens2 = tokenize(text2);

        Set<String> set1 = new HashSet<>(tokens1);
        Set<String> set2 = new HashSet<>(tokens2);

        int intersection = 0;
        for (String token : set1) {
            if (set2.contains(token)) {
                intersection++;
            }
        }

        int union = set1.size() + set2.size() - intersection;
        return union > 0 ? (double) intersection / union : 0;
    }
}
