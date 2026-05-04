package com.resumeforge.controller;

import com.resumeforge.dto.request.GenerateResumeRequest;
import com.resumeforge.dto.request.UpdateResumeRequest;
import com.resumeforge.dto.response.GenerateResumeResponse;
import com.resumeforge.dto.response.UploadResumeResponse;
import com.resumeforge.exception.ResumeForgeException;
import com.resumeforge.model.GeneratedResume;
import com.resumeforge.model.ResumeSession;
import com.resumeforge.service.LatexResumeExportService;
import com.resumeforge.service.ResumeGeneratorService;
import com.resumeforge.service.ResumeParserService;
import com.resumeforge.service.SessionStoreService;
import jakarta.validation.Valid;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/resume")
@Validated
public class ResumeController {

  private static final long MAX_BYTES = 5 * 1024 * 1024;
  private static final Set<String> ALLOWED_TYPES =
      Set.of(
          "application/pdf",
          "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

  private final ResumeParserService resumeParserService;
  private final SessionStoreService sessionStore;
  private final ResumeGeneratorService resumeGeneratorService;
  private final LatexResumeExportService latexResumeExportService;
  private final Path uploadDirectory;

  public ResumeController(
      ResumeParserService resumeParserService,
      SessionStoreService sessionStore,
      ResumeGeneratorService resumeGeneratorService,
      LatexResumeExportService latexResumeExportService,
      @Qualifier("uploadDirectory") Path uploadDirectory) {
    this.resumeParserService = resumeParserService;
    this.sessionStore = sessionStore;
    this.resumeGeneratorService = resumeGeneratorService;
    this.latexResumeExportService = latexResumeExportService;
    this.uploadDirectory = uploadDirectory;
  }

  @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<UploadResumeResponse> uploadResume(
      @RequestParam("file") MultipartFile file) {
    if (file.isEmpty()) {
      throw new ResumeForgeException(
          HttpStatus.BAD_REQUEST, "UNSUPPORTED_FILE_TYPE", "File is required");
    }
    if (file.getSize() > MAX_BYTES) {
      throw new ResumeForgeException(
          HttpStatus.BAD_REQUEST, "FILE_TOO_LARGE", "File must be 5MB or smaller");
    }
    String contentType = file.getContentType();
    if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
      String name = file.getOriginalFilename();
      if (name == null
          || (!name.toLowerCase(Locale.ROOT).endsWith(".pdf")
              && !name.toLowerCase(Locale.ROOT).endsWith(".docx"))) {
        throw new ResumeForgeException(
            HttpStatus.BAD_REQUEST,
            "UNSUPPORTED_FILE_TYPE",
            "Only PDF and DOCX files are supported");
      }
    }

    String text = resumeParserService.extractText(file, contentType != null ? contentType : "");

    ResumeSession session = new ResumeSession();
    session.setParsedText(text);
    session.setOriginalFileName(file.getOriginalFilename());
    try {
      Path dest =
          uploadDirectory.resolve(session.getSessionId() + "_" + safeFilePart(file.getOriginalFilename()));
      Files.write(dest, file.getBytes());
      session.setSavedFilePath(dest);
    } catch (Exception e) {
      throw new ResumeForgeException(
          HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_ERROR", "Could not store upload");
    }

    sessionStore.save(session);

    String preview = text.length() > 200 ? text.substring(0, 200) + "…" : text;
    return ResponseEntity.ok(
        new UploadResumeResponse(session.getSessionId(), file.getOriginalFilename(), preview));
  }

  @PostMapping("/generate")
  public ResponseEntity<GenerateResumeResponse> generateResume(
      @Valid @RequestBody GenerateResumeRequest request) {
    GenerateResumeResponse res = resumeGeneratorService.generate(request);
    return ResponseEntity.ok(res);
  }

  @PutMapping
  public ResponseEntity<Void> updateResume(@Valid @RequestBody UpdateResumeRequest body) {
    sessionStore.updateGeneratedResume(body.getResumeId(), body.getResume());
    return ResponseEntity.noContent().build();
  }

  @GetMapping(value = "/download", produces = MediaType.APPLICATION_PDF_VALUE)
  public ResponseEntity<byte[]> downloadPdf(
      @RequestParam("resume_id") String resumeId,
      @RequestParam("file_name") String fileName) {
    if (!StringUtils.hasText(fileName) || !fileName.matches("^[a-zA-Z0-9_\\- ]{1,100}$")) {
      throw new ResumeForgeException(
          HttpStatus.BAD_REQUEST, "INVALID_FILE_NAME", "Invalid file_name parameter");
    }

    ResumeSession session = sessionStore.requireByResumeId(resumeId);
    GeneratedResume resume = session.getGeneratedResume();
    if (resume == null) {
      throw new ResumeForgeException(
          HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Generated resume not found");
    }

    byte[] pdf = latexResumeExportService.export(resume);
    String safe = fileName.trim();
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + safe + ".pdf\"")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdf);
  }

  private static String safeFilePart(String original) {
    if (!StringUtils.hasText(original)) {
      return "upload";
    }
    String base = original.replaceAll("[^a-zA-Z0-9._-]", "_");
    return base.length() > 120 ? base.substring(0, 120) : base;
  }
}
