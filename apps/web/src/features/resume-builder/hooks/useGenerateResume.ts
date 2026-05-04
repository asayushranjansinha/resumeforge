"use client";

import { useMutation } from "@tanstack/react-query";
import { resumeApi } from "../api/resumeApi";
import type { GenerateResumeRequest } from "../types";

/**
 * React Query mutation for resume generation (optional alternative to {@link useResumeBuilder}).
 */
export function useGenerateResumeMutation() {
  return useMutation({
    mutationFn: ({
      request,
      signal,
    }: {
      request: GenerateResumeRequest;
      signal?: AbortSignal;
    }) => resumeApi.generateResume(request, signal),
  });
}
