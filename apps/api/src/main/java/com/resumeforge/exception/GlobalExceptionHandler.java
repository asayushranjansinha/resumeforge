package com.resumeforge.exception;

import com.resumeforge.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(ResumeForgeException.class)
  public ResponseEntity<ErrorResponse> handleResumeForge(
      ResumeForgeException ex, HttpServletRequest req) {
    log.warn("{}: {}", ex.getCode(), ex.getMessage());
    return ResponseEntity.status(ex.getStatus())
        .body(ErrorResponse.of(ex.getCode(), ex.getMessage(), requestId(req)));
  }

  @ExceptionHandler(PdfGenerationException.class)
  public ResponseEntity<ErrorResponse> handlePdfGeneration(
      PdfGenerationException ex, HttpServletRequest req) {
    log.warn("PDF_GENERATION_FAILED: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(ErrorResponse.of("PDF_GENERATION_FAILED", ex.getMessage(), requestId(req)));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest req) {
    String msg =
        ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
            .collect(Collectors.joining("; "));
    return ResponseEntity.badRequest()
        .body(ErrorResponse.of("VALIDATION_ERROR", msg, requestId(req)));
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ErrorResponse> handleTooLarge(HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            ErrorResponse.of(
                "FILE_TOO_LARGE", "Uploaded file exceeds maximum size", requestId(req)));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest req) {
    log.error("Unhandled error", ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            ErrorResponse.of(
                "INTERNAL_ERROR", "An unexpected error occurred", requestId(req)));
  }

  private static String requestId(HttpServletRequest req) {
    String id = req.getHeader("X-Request-ID");
    return id != null ? id : "";
  }
}
