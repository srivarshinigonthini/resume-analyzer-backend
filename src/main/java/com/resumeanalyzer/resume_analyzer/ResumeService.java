package com.resumeanalyzer.resume_analyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    public Resume processResume(MultipartFile file) throws IOException {
        // Extract text from PDF
        PDDocument document = Loader.loadPDF(file.getBytes());
        PDFTextStripper stripper = new PDFTextStripper();
        String extractedText = stripper.getText(document);
        document.close();

        // Save to database
        Resume resume = new Resume();
        resume.setFileName(file.getOriginalFilename());
        resume.setExtractedText(extractedText);
        resume.setUploadedAt(LocalDateTime.now());
        resumeRepository.save(resume);

        return resume;
    }

    public void saveAnalysis(Long id, String analysis) {
        Resume resume = resumeRepository.findById(id).orElseThrow();
        resume.setAnalysisResult(analysis);
        resumeRepository.save(resume);
    }
}