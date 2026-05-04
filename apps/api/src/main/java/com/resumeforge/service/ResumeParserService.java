package com.resumeforge.service;

import com.resumeforge.exception.ResumeParseException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class ResumeParserService {

  public String extractText(MultipartFile file, String contentType) {
    try {
      byte[] bytes = file.getBytes();
      if ("application/pdf".equalsIgnoreCase(contentType)) {
        return extractPdf(bytes);
      }
      if ("application/vnd.openxmlformats-officedocument.wordprocessingml.document"
          .equalsIgnoreCase(contentType)) {
        return extractDocx(bytes);
      }
      String name = file.getOriginalFilename();
      if (name != null && name.toLowerCase().endsWith(".pdf")) {
        return extractPdf(bytes);
      }
      if (name != null && name.toLowerCase().endsWith(".docx")) {
        return extractDocx(bytes);
      }
      throw new ResumeParseException("Unsupported file type");
    } catch (ResumeParseException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Parse failed: {}", e.getMessage());
      throw new ResumeParseException("Could not extract text from the uploaded file");
    }
  }

  private String extractPdf(byte[] bytes) throws IOException {
    try (PDDocument doc = Loader.loadPDF(bytes)) {
      PDFTextStripper stripper = new PDFTextStripper();
      String text = stripper.getText(doc);
      if (text == null || text.isBlank()) {
        throw new ResumeParseException("No text found in PDF");
      }
      return text.trim();
    }
  }

  private String extractDocx(byte[] bytes) throws IOException {
    try (InputStream in = new ByteArrayInputStream(bytes);
        XWPFDocument doc = new XWPFDocument(in)) {
      StringBuilder sb = new StringBuilder();
      for (XWPFParagraph p : doc.getParagraphs()) {
        sb.append(p.getText()).append('\n');
      }
      String text = sb.toString().trim();
      if (text.isBlank()) {
        throw new ResumeParseException("No text found in DOCX");
      }
      return text;
    }
  }
}
