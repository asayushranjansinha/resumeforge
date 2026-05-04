package com.resumeforge.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record ErrorResponse(
    String error,
    String message,
    Instant timestamp,
    @JsonProperty("request_id") String requestId) {

  public static ErrorResponse of(String code, String message, String requestId) {
    return new ErrorResponse(code, message, Instant.now(), requestId);
  }
}
