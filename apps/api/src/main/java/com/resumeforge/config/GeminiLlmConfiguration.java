package com.resumeforge.config;

import com.resumeforge.service.llm.GeminiVariantLlmService;
import com.resumeforge.service.llm.LlmService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class GeminiLlmConfiguration {

  @Bean
  public LlmService geminiFlashLiteLlmService(WebClient llmWebClient, AppProperties appProperties) {
    return new GeminiVariantLlmService(
        llmWebClient,
        appProperties,
        "gemini_lite",
        appProperties.getLlm().getGemini().getModelLite());
  }

  @Bean
  public LlmService geminiFlashLlmService(WebClient llmWebClient, AppProperties appProperties) {
    return new GeminiVariantLlmService(
        llmWebClient,
        appProperties,
        "gemini_flash",
        appProperties.getLlm().getGemini().getModelFlash());
  }
}
