package com.resumeforge.dto.response;

public record UploadResumeResponse(
    String sessionId, String fileName, String parsedTextPreview) {}
