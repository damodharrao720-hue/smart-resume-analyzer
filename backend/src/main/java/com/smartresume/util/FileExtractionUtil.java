package com.smartresume.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.stream.Collectors;

@Component
public class FileExtractionUtil {

    public String extractTextFromPDF(MultipartFile file) throws IOException {
        try (InputStream stream = file.getInputStream();
             PDDocument document = PDDocument.load(stream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    public String extractTextFromDOCX(MultipartFile file) throws IOException {
        try (InputStream stream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(stream)) {
            return document.getParagraphs().stream()
                    .map(XWPFParagraph::getText)
                    .collect(Collectors.joining("\n"));
        }
    }

    public String extractText(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IllegalArgumentException("File name cannot be null");
        }

        if (fileName.toLowerCase().endsWith(".pdf")) {
            return extractTextFromPDF(file);
        } else if (fileName.toLowerCase().endsWith(".docx")) {
            return extractTextFromDOCX(file);
        } else {
            throw new IllegalArgumentException("Unsupported file type. Please upload PDF or DOCX.");
        }
    }

    public String getFileType(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            return "UNKNOWN";
        }
        if (fileName.toLowerCase().endsWith(".pdf")) {
            return "PDF";
        } else if (fileName.toLowerCase().endsWith(".docx")) {
            return "DOCX";
        }
        return "UNKNOWN";
    }
}
