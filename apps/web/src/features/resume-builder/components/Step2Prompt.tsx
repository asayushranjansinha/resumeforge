"use client";

import { useEffect } from "react";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
  step2Schema,
  type Step2Values,
  AI_PROVIDERS,
  isPlatformGemini,
} from "../schemas/resumeBuilderSchema";
import { AI_PROVIDER_LABELS } from "@/lib/constants";
import type { AIProvider } from "../schemas/resumeBuilderSchema";
import type { WizardState } from "../types";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Label } from "@/components/ui/label";

type Props = {
  state: WizardState;
  onSubmit: (values: {
    jobDescription: string;
    userPrompt: string;
    aiProvider: AIProvider;
    apiKey?: string;
  }) => void;
  onBack: () => void;
};

export function Step2Prompt({ state, onSubmit, onBack }: Props) {
  const form = useForm<Step2Values>({
    resolver: zodResolver(step2Schema),
    defaultValues: {
      jobDescription: state.jobDescription || "",
      userPrompt: state.userPrompt || "",
      aiProvider: state.aiProvider,
      apiKey: state.apiKey || "",
    },
  });

  const provider = useWatch({ control: form.control, name: "aiProvider" });

  useEffect(() => {
    form.reset({
      jobDescription: state.jobDescription || "",
      userPrompt: state.userPrompt || "",
      aiProvider: state.aiProvider,
      apiKey: state.apiKey || "",
    });
  }, [state.jobDescription, state.userPrompt, state.aiProvider, state.apiKey, form]);

  return (
    <Card>
      <CardHeader>
        <CardTitle>Job description and instructions</CardTitle>
        <p className="text-sm text-muted-foreground">
          Paste the job posting and tell the AI how you want your resume
          adjusted.
        </p>
      </CardHeader>
      <Form {...form}>
        <form
          onSubmit={form.handleSubmit((values) =>
            onSubmit({
              jobDescription: values.jobDescription,
              userPrompt: values.userPrompt,
              aiProvider: values.aiProvider,
              apiKey: values.apiKey?.trim() || undefined,
            })
          )}
        >
          <CardContent className="space-y-6">
            <FormField
              control={form.control}
              name="jobDescription"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Target job description</FormLabel>
                  <FormControl>
                    <Textarea
                      placeholder="Paste the full job description (minimum 50 characters)…"
                      className="min-h-[160px] resize-y"
                      disabled={state.isLoading}
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="userPrompt"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>What should change?</FormLabel>
                  <FormControl>
                    <Textarea
                      placeholder="e.g. Emphasize leadership and cloud experience; keep dates as-is."
                      className="min-h-[100px] resize-y"
                      disabled={state.isLoading}
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="aiProvider"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>AI provider</FormLabel>
                  <FormControl>
                    <RadioGroup
                      onValueChange={field.onChange}
                      value={field.value}
                      className="grid gap-3 sm:grid-cols-2"
                      disabled={state.isLoading}
                    >
                      {AI_PROVIDERS.map((p) => (
                        <div
                          key={p}
                          className="flex items-center space-x-2 rounded-lg border p-3 has-[[data-state=checked]]:border-primary"
                        >
                          <RadioGroupItem value={p} id={`provider-${p}`} />
                          <Label
                            htmlFor={`provider-${p}`}
                            className="cursor-pointer text-sm font-normal leading-tight"
                          >
                            {AI_PROVIDER_LABELS[p] ?? p}
                          </Label>
                        </div>
                      ))}
                    </RadioGroup>
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            {!isPlatformGemini(provider ?? "") ? (
              <FormField
                control={form.control}
                name="apiKey"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>API key</FormLabel>
                    <FormControl>
                      <Input
                        type="password"
                        autoComplete="off"
                        placeholder="Your key is only used for this request"
                        disabled={state.isLoading}
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            ) : null}
            {state.error ? (
              <div className="flex flex-col gap-2 rounded-lg border border-destructive/40 bg-destructive/5 p-3 sm:flex-row sm:items-center sm:justify-between">
                <p className="text-sm text-destructive" role="alert">
                  {state.error}
                </p>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={state.isLoading}
                  onClick={() =>
                    form.handleSubmit((values) =>
                      onSubmit({
                        jobDescription: values.jobDescription,
                        userPrompt: values.userPrompt,
                        aiProvider: values.aiProvider,
                        apiKey: values.apiKey?.trim() || undefined,
                      })
                    )()
                  }
                >
                  Retry
                </Button>
              </div>
            ) : null}
          </CardContent>
          <CardFooter className="flex flex-wrap justify-between gap-2">
            <Button
              type="button"
              variant="outline"
              onClick={onBack}
              disabled={state.isLoading}
            >
              Back
            </Button>
            <Button type="submit" disabled={state.isLoading}>
              Generate resume
            </Button>
          </CardFooter>
        </form>
      </Form>
    </Card>
  );
}
