package com.resumeforge.service.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.resumeforge.config.AppProperties;
import com.resumeforge.exception.InvalidApiKeyException;
import com.resumeforge.exception.LlmException;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaudeService implements LlmService {

  private final WebClient llmWebClient;
  private final AppProperties appProperties;
  private final ObjectMapper objectMapper;

  @Override
  public String complete(String systemPrompt, String userMessage, String apiKey) {
    if (!StringUtils.hasText(apiKey)) {
      throw new InvalidApiKeyException("API key is required for Claude");
    }

    String url =
        appProperties.getLlm().getClaude().getBaseUrl().replaceAll("/$", "")
            + "/v1/messages";
    String model = appProperties.getLlm().getClaude().getModel();

    ObjectNode body = objectMapper.createObjectNode();
    body.put("model", model);
    body.put("max_tokens", 8192);
    body.put("system", systemPrompt);
    ArrayNode messages = body.putArray("messages");
    ObjectNode user = messages.addObject();
    user.put("role", "user");
    user.put("content", userMessage);

    Duration blockTimeout =
        Duration.ofSeconds(appProperties.getLlm().getTimeoutSeconds() + 5L);

    try {
      JsonNode root =
          llmWebClient
              .post()
              .uri(url)
              .header("x-api-key", apiKey.trim())
              .header("anthropic-version", "2023-06-01")
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .bodyValue(body)
              .retrieve()
              .bodyToMono(JsonNode.class)
              .block(blockTimeout);

      if (root == null) {
        throw new LlmException("Empty Claude response");
      }
      JsonNode content = root.path("content");
      if (!content.isArray() || content.isEmpty()) {
        throw new LlmException("No content in Claude response");
      }
      return content.get(0).path("text").asText("");
    } catch (WebClientResponseException ex) {
      if (ex.getStatusCode().value() == 401 || ex.getStatusCode().value() == 403) {
        throw new InvalidApiKeyException("Claude rejected the API key");
      }
      throw new LlmException(
          "Claude error (" + ex.getStatusCode().value() + "): " + ex.getMessage());
    } catch (IllegalStateException ex) {
      if (ex.getMessage() != null && ex.getMessage().contains("Timeout")) {
        throw new LlmException(
            "LLM_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT, "The AI request timed out");
      }
      throw ex;
    } catch (InvalidApiKeyException | LlmException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Claude failed: {}", e.toString());
      throw new LlmException("Claude request failed: " + e.getMessage());
    }
  }

  @Override
  public String getProviderName() {
    return "claude";
  }
}
