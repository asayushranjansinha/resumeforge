package com.resumeforge.exception;

import org.springframework.http.HttpStatus;

public class InvalidApiKeyException extends ResumeForgeException {
  public InvalidApiKeyException(String message) {
    super(HttpStatus.UNAUTHORIZED, "INVALID_API_KEY", message);
  }
}
