package com.resumeforge.controller;

import com.resumeforge.config.AppProperties;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HealthController {

  private final AppProperties appProperties;

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok", "version", appProperties.getVersion());
  }
}
