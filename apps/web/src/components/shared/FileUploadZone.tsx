"use client";

import { useCallback, useState } from "react";
import { UploadCloudIcon } from "lucide-react";
import { cn } from "@/lib/utils";
import { MAX_RESUME_FILE_BYTES } from "@/lib/constants";
import { SUPPORTED_FILE_TYPES } from "@/features/resume-builder/schemas/resumeBuilderSchema";
import { buttonVariants } from "@/components/ui/button";

type Props = {
  disabled?: boolean;
  onFileSelected: (file: File) => void;
  error?: string | null;
};

function validateFile(file: File): string | null {
  if (
    !SUPPORTED_FILE_TYPES.includes(
      file.type as (typeof SUPPORTED_FILE_TYPES)[number]
    )
  ) {
    return "Only PDF and DOCX files are supported.";
  }
  if (file.size > MAX_RESUME_FILE_BYTES) {
    return "File must be smaller than 5MB.";
  }
  return null;
}

export function FileUploadZone({
  disabled,
  onFileSelected,
  error: externalError,
}: Props) {
  const [dragActive, setDragActive] = useState(false);
  const [localError, setLocalError] = useState<string | null>(null);
  const error = externalError ?? localError;

  const processFile = useCallback(
    (file: File | undefined) => {
      if (!file) return;
      const msg = validateFile(file);
      if (msg) {
        setLocalError(msg);
        return;
      }
      setLocalError(null);
      onFileSelected(file);
    },
    [onFileSelected]
  );

  const onInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    processFile(file);
    e.target.value = "";
  };

  const onDrop = (e: React.DragEvent) => {
    e.preventDefault();
    setDragActive(false);
    if (disabled) return;
    const file = e.dataTransfer.files?.[0];
    processFile(file);
  };

  return (
    <div className="space-y-3">
      <div
        onDragEnter={(e) => {
          e.preventDefault();
          if (!disabled) setDragActive(true);
        }}
        onDragOver={(e) => {
          e.preventDefault();
          if (!disabled) setDragActive(true);
        }}
        onDragLeave={() => setDragActive(false)}
        onDrop={onDrop}
        className={cn(
          "flex flex-col items-center justify-center gap-4 rounded-xl border-2 border-dashed p-10 transition-colors",
          dragActive && "border-primary bg-primary/5",
          disabled && "pointer-events-none opacity-60",
          error && "border-destructive/60"
        )}
      >
        <UploadCloudIcon className="size-12 text-muted-foreground" />
        <div className="text-center">
          <p className="font-medium">Drop your resume here</p>
          <p className="text-sm text-muted-foreground">
            PDF or DOCX, max 5MB
          </p>
        </div>
        <label
          className={cn(
            buttonVariants({ variant: "secondary" }),
            disabled && "pointer-events-none opacity-50",
            "cursor-pointer"
          )}
        >
          Browse files
          <input
            type="file"
            className="sr-only"
            accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            disabled={disabled}
            onChange={onInputChange}
          />
        </label>
      </div>
      {error ? (
        <p className="text-sm text-destructive" role="alert">
          {error}
        </p>
      ) : null}
    </div>
  );
}
