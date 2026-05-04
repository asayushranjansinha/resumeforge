package com.resumeforge.service.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.resumeforge.config.AppProperties;
import com.resumeforge.exception.InvalidApiKeyException;
import com.resumeforge.exception.LlmException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Shared Gemini Generative Language API call; two Spring beans bind different model IDs
 * (Flash-Lite vs Flash) under distinct {@link #getProviderName()} values.
 */
@RequiredArgsConstructor
@Slf4j
public class GeminiVariantLlmService implements LlmService {

  private final WebClient llmWebClient;
  private final AppProperties appProperties;
  private final String providerName;
  private final String modelId;

  @Override
  public String complete(String systemPrompt, String userMessage, String apiKey) {
    String effectiveKey =
        StringUtils.hasText(apiKey)
            ? apiKey.trim()
            : appProperties.getLlm().getGemini().getApiKey();
    if (!StringUtils.hasText(effectiveKey)) {
      throw new InvalidApiKeyException("Gemini API key is not configured");
    }

    String base = appProperties.getLlm().getGemini().getBaseUrl().replaceAll("/$", "");
    String url = base + "/models/" + modelId + ":generateContent?key=" + effectiveKey;

    Map<String, Object> body =
        Map.of(
            "systemInstruction",
            Map.of("parts", List.of(Map.of("text", systemPrompt))),
            "contents",
            List.of(
                Map.of("role", "user", "parts", List.of(Map.of("text", userMessage)))));

    try {
      Duration blockTimeout =
          Duration.ofSeconds(appProperties.getLlm().getTimeoutSeconds() + 5L);
      JsonNode root;
      try {
        root =
            llmWebClient
                .post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(blockTimeout);
      } catch (WebClientResponseException ex) {
        if (ex.getStatusCode().value() == 401 || ex.getStatusCode().value() == 403) {
          throw new InvalidApiKeyException("Gemini rejected the API key");
        }
        throw new LlmException(
            "Gemini error (" + ex.getStatusCode().value() + "): " + ex.getMessage());
      } catch (IllegalStateException ex) {
        if (ex.getMessage() != null && ex.getMessage().contains("Timeout")) {
          throw new LlmException(
              "LLM_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT, "The AI request timed out");
        }
        throw ex;
      }

      if (root == null) {
        throw new LlmException("Empty Gemini response");
      }
      JsonNode candidates = root.path("candidates");
      if (!candidates.isArray() || candidates.isEmpty()) {
        throw new LlmException("No candidates in Gemini response");
      }
      JsonNode parts = candidates.get(0).path("content").path("parts");
      if (!parts.isArray() || parts.isEmpty()) {
        throw new LlmException("No text parts in Gemini response");
      }
      return parts.get(0).path("text").asText("");
    } catch (InvalidApiKeyException | LlmException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Gemini call failed: {}", e.toString());
      Throwable c = e.getCause();
      if (c instanceof java.util.concurrent.TimeoutException) {
        throw new LlmException(
            "LLM_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT, "The AI request timed out");
      }
      throw new LlmException("Gemini request failed: " + e.getMessage());
    }
  }

  @Override
  public String getProviderName() {
    return providerName;
  }
}
