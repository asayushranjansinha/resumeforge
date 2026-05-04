package com.resumeforge.service.llm;

public interface LlmService {

  String complete(String systemPrompt, String userMessage, String apiKey);

  String getProviderName();
}
