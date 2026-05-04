package com.resumeforge.exception;

import org.springframework.http.HttpStatus;

public class LlmJsonParseException extends ResumeForgeException {
  public LlmJsonParseException(String message) {
    super(HttpStatus.UNPROCESSABLE_ENTITY, "LLM_JSON_PARSE_FAILED", message);
  }
}
