package com.resumeanalyzer.resume_analyzer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
@CrossOrigin(origins = "http://localhost:3000")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("role") String role) {
        try {
            // Step 1 - Extract text from PDF
            Resume resume = resumeService.processResume(file);

            // Step 2 - Analyze with Groq AI
            String analysis = geminiService.analyzeResume(resume.getExtractedText(), role);

            // Step 3 - Save analysis to database
            resumeService.saveAnalysis(resume.getId(), analysis);

            // Step 4 - Return response
            Map<String, Object> response = new HashMap<>();
            response.put("resume", resume);
            response.put("analysis", analysis);
            return ResponseEntity.ok(response);

        } catch (IOException | InterruptedException e) {
            return ResponseEntity.status(500)
                    .body("Error: " + e.getMessage());
        }
    }
}