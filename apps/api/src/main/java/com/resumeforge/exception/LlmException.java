package com.resumeforge.exception;

import org.springframework.http.HttpStatus;

public class LlmException extends ResumeForgeException {
  public LlmException(String message) {
    super(HttpStatus.BAD_GATEWAY, "LLM_CALL_FAILED", message);
  }

  public LlmException(String code, HttpStatus status, String message) {
    super(status, code, message);
  }
}
