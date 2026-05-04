"use client";

import axios from "axios";
import { useState, useCallback, useRef } from "react";
import { resumeApi } from "../api/resumeApi";
import type { WizardState, WizardStep, GeneratedResume } from "../types";
import {
  type AIProvider,
  isPlatformGemini,
} from "../schemas/resumeBuilderSchema";

const initialState: WizardState = {
  currentStep: 1,
  resumeFile: null,
  jobDescription: "",
  userPrompt: "",
  aiProvider: "gemini_lite",
  apiKey: "",
  sessionId: null,
  generatedResumeId: null,
  generatedResumeContent: null,
  isLoading: false,
  error: null,
};

export function useResumeBuilder() {
  const [state, setState] = useState<WizardState>(initialState);
  const generateAbortRef = useRef<AbortController | null>(null);

  const setStep = useCallback((step: WizardStep) => {
    setState((s) => ({ ...s, currentStep: step, error: null }));
  }, []);

  const cancelGenerate = useCallback(() => {
    generateAbortRef.current?.abort();
    generateAbortRef.current = null;
  }, []);

  const backToUpload = useCallback(() => {
    cancelGenerate();
    setState((s) => ({
      ...s,
      currentStep: 1,
      sessionId: null,
      resumeFile: null,
      error: null,
      isLoading: false,
    }));
  }, [cancelGenerate]);

  const handleUpload = useCallback(async (file: File) => {
    setState((s) => ({ ...s, isLoading: true, error: null, resumeFile: file }));
    try {
      const res = await resumeApi.uploadResume(file);
      setState((s) => ({
        ...s,
        sessionId: res.session_id,
        isLoading: false,
        currentStep: 2,
      }));
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : "Upload failed";
      setState((s) => ({ ...s, isLoading: false, error: message }));
    }
  }, []);

  const handleGenerate = useCallback(
    async (opts: {
      jobDescription: string;
      userPrompt: string;
      aiProvider: AIProvider;
      apiKey?: string;
    }) => {
      if (!state.sessionId) return;
      generateAbortRef.current?.abort();
      const ac = new AbortController();
      generateAbortRef.current = ac;

      setState((s) => ({
        ...s,
        isLoading: true,
        error: null,
        currentStep: 3,
        jobDescription: opts.jobDescription,
        userPrompt: opts.userPrompt,
        aiProvider: opts.aiProvider,
        apiKey: opts.apiKey ?? "",
      }));
      try {
        const res = await resumeApi.generateResume(
          {
            session_id: state.sessionId,
            job_description: opts.jobDescription,
            user_prompt: opts.userPrompt,
            ai_provider: opts.aiProvider,
            ...(isPlatformGemini(opts.aiProvider)
              ? opts.apiKey?.trim()
                ? { api_key: opts.apiKey.trim() }
                : {}
              : { api_key: opts.apiKey!.trim() }),
          },
          ac.signal
        );
        setState((s) => ({
          ...s,
          isLoading: false,
          generatedResumeId: res.resume_id,
          generatedResumeContent: res.resume,
          currentStep: 4,
          error: null,
        }));
      } catch (err: unknown) {
        if (
          axios.isAxiosError(err) &&
          (err.code === "ERR_CANCELED" || err.message === "canceled")
        ) {
          setState((s) => ({
            ...s,
            isLoading: false,
            currentStep: 2,
            error: null,
          }));
          return;
        }
        const message =
          err instanceof Error ? err.message : "Generation failed";
        setState((s) => ({
          ...s,
          isLoading: false,
          error: message,
          currentStep: 2,
        }));
      } finally {
        generateAbortRef.current = null;
      }
    },
    [state.sessionId]
  );

  const handleDownload = useCallback(
    async (fileName: string, resume: GeneratedResume) => {
      if (!state.generatedResumeId) return;
      setState((s) => ({ ...s, isLoading: true, error: null }));
      try {
        await resumeApi.updateResume(state.generatedResumeId, resume);
        const blob = await resumeApi.downloadPdf(
          state.generatedResumeId,
          fileName
        );
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `${fileName}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
        setState((s) => ({ ...s, isLoading: false }));
      } catch (err: unknown) {
        const message = err instanceof Error ? err.message : "Download failed";
        setState((s) => ({ ...s, isLoading: false, error: message }));
        throw err;
      }
    },
    [state.generatedResumeId]
  );

  const setEditedResume = useCallback((resume: GeneratedResume) => {
    setState((s) => ({ ...s, generatedResumeContent: resume }));
  }, []);

  const reset = useCallback(() => {
    cancelGenerate();
    setState(initialState);
  }, [cancelGenerate]);

  return {
    state,
    setStep,
    backToUpload,
    handleUpload,
    handleGenerate,
    handleDownload,
    setEditedResume,
    reset,
    cancelGenerate,
  };
}
