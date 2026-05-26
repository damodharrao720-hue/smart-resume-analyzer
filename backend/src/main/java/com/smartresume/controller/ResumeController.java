package com.smartresume.controller;

import com.smartresume.dto.*;
import com.smartresume.entity.User;
import com.smartresume.security.JwtTokenProvider;
import com.smartresume.security.RateLimitService;
import com.smartresume.service.AuthService;
import com.smartresume.service.ResumeAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/resumes")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ResumeController {

    @Autowired
    private ResumeAnalysisService resumeAnalysisService;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private RateLimitService rateLimitService;

    private User getUserFromHeader(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid authorization header");
        }

        String token = authHeader.substring(7);
        if (!jwtTokenProvider.validateToken(token)) {
            throw new RuntimeException("Invalid token");
        }

        String email = jwtTokenProvider.getUserEmailFromToken(token);
        return authService.getUserByEmail(email);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String authHeader) {
        try {
            User user = getUserFromHeader(authHeader);

            // Rate limiting
            Long userId = user.getId();
            if (!rateLimitService.allowRequest(userId.toString())) {
                return ResponseEntity.status(429).body(Map.of("error", "Rate limit exceeded"));
            }

            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
            }

            String fileName = file.getOriginalFilename();
            if (fileName == null || (!fileName.toLowerCase().endsWith(".pdf") && !fileName.toLowerCase().endsWith(".docx"))) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only PDF and DOCX files are supported"));
            }

            ResumeUploadResponse response = resumeAnalysisService.uploadResume(file, user);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("Error processing file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing file: " + e.getMessage()));
        } catch (Exception e) {
            log.error("Upload failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeResume(
            @RequestBody AnalysisRequest request,
            @RequestHeader("Authorization") String authHeader) {
        try {
            User user = getUserFromHeader(authHeader);

            // Rate limiting
            if (!rateLimitService.allowRequest(user.getId().toString())) {
                return ResponseEntity.status(429).body(Map.of("error", "Rate limit exceeded"));
            }

            AnalysisResponse response = resumeAnalysisService.analyzeResume(request, user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Analysis failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getResumeHistory(
            @RequestHeader("Authorization") String authHeader) {
        try {
            User user = getUserFromHeader(authHeader);
            List<ResumeHistoryItem> history = resumeAnalysisService.getUserResumeHistory(user);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            log.error("Failed to fetch history", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{resumeId}")
    public ResponseEntity<?> getResumeDetails(
            @PathVariable Long resumeId,
            @RequestHeader("Authorization") String authHeader) {
        try {
            User user = getUserFromHeader(authHeader);
            ResumeUploadResponse response = resumeAnalysisService.getResumeDetails(resumeId, user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch resume details", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/rate-limit/remaining")
    public ResponseEntity<?> getRateLimitRemaining(
            @RequestHeader("Authorization") String authHeader) {
        try {
            User user = getUserFromHeader(authHeader);
            long remaining = rateLimitService.getAvailableTokens(user.getId().toString());
            return ResponseEntity.ok(Map.of("remaining", remaining));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
