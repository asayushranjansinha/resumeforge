package com.resumeforge.service;

import com.resumeforge.dto.request.GenerateResumeRequest;
import com.resumeforge.dto.response.GenerateResumeResponse;
import com.resumeforge.model.GeneratedResume;
import com.resumeforge.model.ResumeSession;
import com.resumeforge.service.llm.LlmClientRegistry;
import com.resumeforge.service.llm.LlmService;
import com.resumeforge.util.JsonUtils;
import com.resumeforge.util.PromptBuilder;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeGeneratorService {

  private final SessionStoreService sessionStore;
  private final PromptBuilder promptBuilder;
  private final JsonUtils jsonUtils;
  private final LlmClientRegistry llmClientRegistry;

  public GenerateResumeResponse generate(GenerateResumeRequest request) {
    ResumeSession session = sessionStore.requireSession(request.getSessionId());
    String system = PromptBuilder.SYSTEM_PROMPT_TEMPLATE;
    String userMessage =
        promptBuilder.buildUserMessage(
            session.getParsedText(),
            request.getJobDescription(),
            request.getUserPrompt());

    LlmService llm = llmClientRegistry.get(request.getAiProvider());
    String raw = llm.complete(system, userMessage, request.getApiKey());

    GeneratedResume resume = jsonUtils.parseOrFallback(raw);
    String resumeId = UUID.randomUUID().toString();
    sessionStore.attachGenerated(request.getSessionId(), resumeId, resume);

    return new GenerateResumeResponse(resumeId, resume, llm.getProviderName(), null);
  }
}
