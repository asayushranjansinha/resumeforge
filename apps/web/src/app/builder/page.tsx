"use client";

import { useResumeBuilder } from "@/features/resume-builder/hooks/useResumeBuilder";
import { StepIndicator } from "@/features/resume-builder/components/StepIndicator";
import { Step1Upload } from "@/features/resume-builder/components/Step1Upload";
import { Step2Prompt } from "@/features/resume-builder/components/Step2Prompt";
import { Step3Generate } from "@/features/resume-builder/components/Step3Generate";
import { Step4Preview } from "@/features/resume-builder/components/Step4Preview";
import { BackendStatus } from "@/features/resume-builder/components/BackendStatus";
import { ErrorBoundary } from "@/components/shared/ErrorBoundary";
import { APP_NAME } from "@/lib/constants";
import { useToast } from "@/hooks/useToast";
import { useEffect, useRef } from "react";

export default function BuilderPage() {
  const { success, error: toastError } = useToast();
  const {
    state,
    setStep,
    backToUpload,
    handleUpload,
    handleGenerate,
    handleDownload,
    setEditedResume,
    reset,
    cancelGenerate,
  } = useResumeBuilder();

  const prevStepRef = useRef(state.currentStep);

  useEffect(() => {
    if (
      prevStepRef.current === 1 &&
      state.currentStep === 2 &&
      !state.error
    ) {
      success("Resume uploaded. Continue with your job description.");
    }
    prevStepRef.current = state.currentStep;
  }, [state.currentStep, state.error, success]);

  useEffect(() => {
    if (state.error && state.currentStep === 1) {
      toastError(state.error);
    }
  }, [state.error, state.currentStep, toastError]);

  return (
    <ErrorBoundary>
      <div className="w-full px-4 py-10 sm:px-6 lg:px-8 xl:px-10">
        <header className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h1 className="text-2xl font-semibold tracking-tight">
              {APP_NAME}
            </h1>
            <p className="text-sm text-muted-foreground">
              Tailor your resume to any job with AI.
            </p>
          </div>
          <div className="flex flex-col items-start gap-2 sm:items-end">
            <BackendStatus />
            <button
              type="button"
              className="text-xs text-muted-foreground underline-offset-4 hover:underline"
              onClick={() => {
                reset();
                success("Started a new session.");
              }}
            >
              Start over
            </button>
          </div>
        </header>

        <StepIndicator currentStep={state.currentStep} />

        {state.currentStep === 1 ? (
          <Step1Upload state={state} onUpload={handleUpload} />
        ) : null}

        {state.currentStep === 2 ? (
          <Step2Prompt
            state={state}
            onSubmit={handleGenerate}
            onBack={backToUpload}
          />
        ) : null}

        {state.currentStep === 3 ? (
          <Step3Generate onCancel={cancelGenerate} />
        ) : null}

        {state.currentStep === 4 && state.generatedResumeContent ? (
          <Step4Preview
            key={state.generatedResumeId ?? "preview"}
            resume={state.generatedResumeContent}
            resumeId={state.generatedResumeId ?? ""}
            onResumeChange={setEditedResume}
            onDownload={handleDownload}
            onBack={() => setStep(2)}
            onReset={() => {
              reset();
              success("Session cleared.");
            }}
            isLoading={state.isLoading}
          />
        ) : null}
      </div>
    </ErrorBoundary>
  );
}
