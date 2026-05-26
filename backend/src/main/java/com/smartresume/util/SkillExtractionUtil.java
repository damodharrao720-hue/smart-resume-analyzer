package com.smartresume.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class SkillExtractionUtil {

    private static final Map<String, List<String>> SKILL_KEYWORDS = new HashMap<>();

    static {
        // Programming Languages
        SKILL_KEYWORDS.put("JAVA", List.of("java", "jvm", "springframework", "spring boot", "spring"));
        SKILL_KEYWORDS.put("PYTHON", List.of("python", "django", "flask", "fastapi", "pandas", "numpy", "scikit-learn"));
        SKILL_KEYWORDS.put("JAVASCRIPT", List.of("javascript", "nodejs", "express", "reactjs", "react", "angular", "vuejs", "typescript"));
        SKILL_KEYWORDS.put("CSHARP", List.of("c#", "csharp", ".net", "asp.net", "dotnet"));
        SKILL_KEYWORDS.put("GO", List.of("golang", "go"));
        SKILL_KEYWORDS.put("RUST", List.of("rust"));
        SKILL_KEYWORDS.put("SQL", List.of("sql", "mysql", "postgresql", "oracle", "sql server"));

        // Databases
        SKILL_KEYWORDS.put("MYSQL", List.of("mysql", "mariadb"));
        SKILL_KEYWORDS.put("POSTGRESQL", List.of("postgresql", "postgres"));
        SKILL_KEYWORDS.put("MONGODB", List.of("mongodb", "nosql"));
        SKILL_KEYWORDS.put("REDIS", List.of("redis", "cache"));
        SKILL_KEYWORDS.put("ELASTICSEARCH", List.of("elasticsearch"));

        // Cloud Services
        SKILL_KEYWORDS.put("AWS", List.of("amazon web services", "aws", "ec2", "s3", "lambda", "rds"));
        SKILL_KEYWORDS.put("AZURE", List.of("microsoft azure", "azure", "app service", "app insights"));
        SKILL_KEYWORDS.put("GCP", List.of("google cloud", "gcp", "bigquery"));

        // Tools & Technologies
        SKILL_KEYWORDS.put("DOCKER", List.of("docker", "containerization"));
        SKILL_KEYWORDS.put("KUBERNETES", List.of("kubernetes", "k8s"));
        SKILL_KEYWORDS.put("GIT", List.of("git", "github", "gitlab", "bitbucket", "version control"));
        SKILL_KEYWORDS.put("JENKINS", List.of("jenkins", "ci/cd", "continuous integration"));
        SKILL_KEYWORDS.put("JIRA", List.of("jira"));
        SKILL_KEYWORDS.put("MAVEN", List.of("maven"));
        SKILL_KEYWORDS.put("GRADLE", List.of("gradle"));

        // Frameworks & Libraries
        SKILL_KEYWORDS.put("SPRING", List.of("spring", "spring boot", "spring mvc", "spring data"));
        SKILL_KEYWORDS.put("REACT", List.of("react", "reactjs", "react.js", "redux"));
        SKILL_KEYWORDS.put("ANGULAR", List.of("angular"));
        SKILL_KEYWORDS.put("VUE", List.of("vue", "vuejs", "vue.js"));
        SKILL_KEYWORDS.put("HIBERNATE", List.of("hibernate", "jpa", "orm"));
        SKILL_KEYWORDS.put("MICROSERVICES", List.of("microservices", "microservice"));

        // Soft Skills
        SKILL_KEYWORDS.put("LEADERSHIP", List.of("leadership", "leader", "leading"));
        SKILL_KEYWORDS.put("COMMUNICATION", List.of("communication", "communicat"));
        SKILL_KEYWORDS.put("TEAMWORK", List.of("teamwork", "team player", "collaboration"));
        SKILL_KEYWORDS.put("PROBLEM_SOLVING", List.of("problem solving", "problem-solving", "analytical"));
        SKILL_KEYWORDS.put("PROJECT_MANAGEMENT", List.of("project management", "agile", "scrum"));
    }

    public Set<String> extractSkills(String text) {
        Set<String> extractedSkills = new HashSet<>();
        String lowerText = text.toLowerCase();

        for (Map.Entry<String, List<String>> entry : SKILL_KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (lowerText.contains(keyword)) {
                    extractedSkills.add(entry.getKey());
                    break;
                }
            }
        }

        return extractedSkills;
    }

    public List<String> getTopSkills(String text, int limit) {
        Set<String> skills = extractSkills(text);
        return new ArrayList<>(skills).stream()
                .limit(limit)
                .sorted()
                .toList();
    }

    public Set<String> findMissingSkills(Set<String> resumeSkills, String jobDescription) {
        Set<String> jobSkills = extractSkills(jobDescription);
        Set<String> missing = new HashSet<>(jobSkills);
        missing.removeAll(resumeSkills);
        return missing;
    }

    public Set<String> findMatchingSkills(Set<String> resumeSkills, String jobDescription) {
        Set<String> jobSkills = extractSkills(jobDescription);
        Set<String> matching = new HashSet<>(resumeSkills);
        matching.retainAll(jobSkills);
        return matching;
    }

    public double calculateSkillMatchPercentage(Set<String> resumeSkills, String jobDescription) {
        Set<String> jobSkills = extractSkills(jobDescription);
        if (jobSkills.isEmpty()) {
            return 0;
        }

        Set<String> matching = new HashSet<>(resumeSkills);
        matching.retainAll(jobSkills);

        return (double) matching.size() / jobSkills.size() * 100;
    }
}
