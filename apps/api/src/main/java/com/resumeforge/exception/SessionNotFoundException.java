package com.resumeforge.exception;

import org.springframework.http.HttpStatus;

public class SessionNotFoundException extends ResumeForgeException {
  public SessionNotFoundException() {
    super(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Session not found or expired");
  }
}
