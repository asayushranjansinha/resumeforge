package com.resumeforge.service.llm;

import com.resumeforge.exception.LlmException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class LlmClientRegistry {

  private final Map<String, LlmService> byName;

  public LlmClientRegistry(List<LlmService> services) {
    this.byName =
        services.stream()
            .collect(
                Collectors.toMap(
                    s -> s.getProviderName().toLowerCase(), Function.identity()));
  }

  public LlmService get(String provider) {
    LlmService s = byName.get(provider.toLowerCase());
    if (s == null) {
      throw new LlmException(
          "UNSUPPORTED_PROVIDER",
          HttpStatus.BAD_REQUEST,
          "Unknown ai_provider: " + provider);
    }
    return s;
  }
}
