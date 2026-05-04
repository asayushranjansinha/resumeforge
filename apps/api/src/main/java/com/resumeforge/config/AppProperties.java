package com.resumeforge.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

  private String version = "0.0.1-SNAPSHOT";
  private Storage storage = new Storage();
  private Cors cors = new Cors();
  private Llm llm = new Llm();
  private Latex latex = new Latex();

  @Data
  public static class Storage {
    private String uploadDir;
    private String outputDir;
  }

  @Data
  public static class Cors {
    private java.util.List<String> allowedOrigins = java.util.List.of();
  }

  @Data
  public static class Latex {
    /** pdflatex or full path (must be on PATH or absolute). */
    private String binary = "pdflatex";
    private int timeoutSeconds = 120;
    /** hyperref often needs 2 runs */
    private int passes = 2;
  }

  @Data
  public static class Llm {
    private int timeoutSeconds = 90;
    private String freeProvider = "gemini_lite";
    private Claude claude = new Claude();
    private OpenAi openai = new OpenAi();
    private Gemini gemini = new Gemini();

    @Data
    public static class Claude {
      private String baseUrl = "https://api.anthropic.com";
      private String model = "claude-3-5-sonnet-20241022";
    }

    @Data
    public static class OpenAi {
      private String baseUrl = "https://api.openai.com";
      private String model = "gpt-4o-mini";
    }

    @Data
    public static class Gemini {
      private String apiKey = "";
      /** Gemini 3.1 Flash-Lite — lowest cost (default for platform Gemini). */
      private String modelLite = "gemini-3.1-flash-lite-preview";
      /** Gemini 3 Flash — higher speed/quality vs Flash-Lite. */
      private String modelFlash = "gemini-3-flash-preview";
      private String baseUrl = "https://generativelanguage.googleapis.com/v1beta";
    }
  }
}
