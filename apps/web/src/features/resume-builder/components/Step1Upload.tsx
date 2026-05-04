"use client";

import { FileUploadZone } from "@/components/shared/FileUploadZone";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import type { WizardState } from "../types";

type Props = {
  state: WizardState;
  onUpload: (file: File) => void;
};

export function Step1Upload({ state, onUpload }: Props) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Upload your resume</CardTitle>
        <p className="text-sm text-muted-foreground">
          We extract text from your PDF or Word file to tailor it to your target
          role.
        </p>
      </CardHeader>
      <CardContent>
        <FileUploadZone
          disabled={state.isLoading}
          onFileSelected={onUpload}
          error={state.error}
        />
      </CardContent>
    </Card>
  );
}
