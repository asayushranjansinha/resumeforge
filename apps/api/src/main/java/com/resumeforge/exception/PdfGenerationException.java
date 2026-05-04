package com.resumeforge.exception;

/** Thrown when the LaTeX / pdflatex PDF pipeline fails; details are logged at ERROR separately. */
public class PdfGenerationException extends RuntimeException {

  public PdfGenerationException(String message) {
    super(message);
  }
}
