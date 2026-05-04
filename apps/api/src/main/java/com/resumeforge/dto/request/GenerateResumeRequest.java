package com.resumeforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GenerateResumeRequest {

  @NotBlank(message = "session_id is required")
  private String sessionId;

  @NotBlank
  @Size(min = 50, max = 5000)
  private String jobDescription;

  @NotBlank
  @Size(min = 10, max = 1000)
  private String userPrompt;

  @NotBlank
  @Pattern(
      regexp = "claude|openai|gemini_lite|gemini_flash",
      message = "Invalid ai_provider")
  private String aiProvider;

  /** User-supplied key for paid providers; omitted for platform Gemini. */
  private String apiKey;
}
