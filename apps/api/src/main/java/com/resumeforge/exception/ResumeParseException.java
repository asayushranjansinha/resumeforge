package com.resumeforge.exception;

import org.springframework.http.HttpStatus;

public class ResumeParseException extends ResumeForgeException {
  public ResumeParseException(String message) {
    super(HttpStatus.UNPROCESSABLE_ENTITY, "RESUME_PARSE_FAILED", message);
  }
}
