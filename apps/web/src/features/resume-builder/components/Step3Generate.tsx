"use client";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { PageLoader } from "@/components/shared/PageLoader";

type Props = {
  onCancel: () => void;
};

export function Step3Generate({ onCancel }: Props) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Generating your resume</CardTitle>
        <p className="text-sm text-muted-foreground">
          This usually takes under a minute. You can cancel to return and edit
          your inputs.
        </p>
      </CardHeader>
      <CardContent className="space-y-6">
        <PageLoader label="Calling AI and structuring your resume…" />
        <div className="flex justify-center">
          <Button type="button" variant="outline" onClick={onCancel}>
            Cancel
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}
