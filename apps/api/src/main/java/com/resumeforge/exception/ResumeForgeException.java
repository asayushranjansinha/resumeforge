package com.resumeforge.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResumeForgeException extends RuntimeException {

  private final String code;
  private final HttpStatus status;

  public ResumeForgeException(HttpStatus status, String code, String message) {
    super(message);
    this.code = code;
    this.status = status;
  }
}
