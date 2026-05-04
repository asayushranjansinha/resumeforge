package com.resumeforge.dto.response;

import com.resumeforge.model.GeneratedResume;

public record GenerateResumeResponse(
    String resumeId, GeneratedResume resume, String providerUsed, Long tokensUsed) {}
