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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenAiService implements LlmService {

  private final WebClient llmWebClient;
  private final AppProperties appProperties;
  private final ObjectMapper objectMapper;

  @Override
  public String complete(String systemPrompt, String userMessage, String apiKey) {
    if (!StringUtils.hasText(apiKey)) {
      throw new InvalidApiKeyException("API key is required for OpenAI");
    }

    String url =
        appProperties.getLlm().getOpenai().getBaseUrl().replaceAll("/$", "")
            + "/v1/chat/completions";
    String model = appProperties.getLlm().getOpenai().getModel();

    ObjectNode body = objectMapper.createObjectNode();
    body.put("model", model);
    ObjectNode fmt = body.putObject("response_format");
    fmt.put("type", "json_object");
    ArrayNode messages = body.putArray("messages");
    ObjectNode sys = messages.addObject();
    sys.put("role", "system");
    sys.put("content", systemPrompt);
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
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey.trim())
              .contentType(MediaType.APPLICATION_JSON)
              .bodyValue(body)
              .retrieve()
              .bodyToMono(JsonNode.class)
              .block(blockTimeout);

      if (root == null) {
        throw new LlmException("Empty OpenAI response");
      }
      JsonNode choices = root.path("choices");
      if (!choices.isArray() || choices.isEmpty()) {
        throw new LlmException("No choices in OpenAI response");
      }
      return choices.get(0).path("message").path("content").asText("");
    } catch (WebClientResponseException ex) {
      if (ex.getStatusCode().value() == 401 || ex.getStatusCode().value() == 403) {
        throw new InvalidApiKeyException("OpenAI rejected the API key");
      }
      throw new LlmException(
          "OpenAI error (" + ex.getStatusCode().value() + "): " + ex.getMessage());
    } catch (IllegalStateException ex) {
      if (ex.getMessage() != null && ex.getMessage().contains("Timeout")) {
        throw new LlmException(
            "LLM_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT, "The AI request timed out");
      }
      throw ex;
    } catch (InvalidApiKeyException | LlmException e) {
      throw e;
    } catch (Exception e) {
      log.warn("OpenAI failed: {}", e.toString());
      throw new LlmException("OpenAI request failed: " + e.getMessage());
    }
  }

  @Override
  public String getProviderName() {
    return "openai";
  }
}
