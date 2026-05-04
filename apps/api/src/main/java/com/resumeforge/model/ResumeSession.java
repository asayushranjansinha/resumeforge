package com.resumeforge.model;

import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import lombok.Data;

@Data
public class ResumeSession {
  private final String sessionId = UUID.randomUUID().toString();
  private String parsedText;
  private String originalFileName;
  private Path savedFilePath;
  private Instant createdAt = Instant.now();
  private GeneratedResume generatedResume;
  private String resumeId;
}
