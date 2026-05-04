import { z } from "zod";

export const SUPPORTED_FILE_TYPES = [
  "application/pdf",
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
] as const;

export const AI_PROVIDERS = [
  "gemini_lite",
  "gemini_flash",
  "claude",
  "openai",
] as const;

export const PLATFORM_GEMINI_PROVIDERS = ["gemini_lite", "gemini_flash"] as const;

export function isPlatformGemini(provider: string): boolean {
  return (PLATFORM_GEMINI_PROVIDERS as readonly string[]).includes(provider);
}

export type AIProvider = (typeof AI_PROVIDERS)[number];

export const step1Schema = z.object({
  resumeFile: z
    .instanceof(File, { message: "Please choose a file" })
    .refine(
      (f) => SUPPORTED_FILE_TYPES.includes(f.type as (typeof SUPPORTED_FILE_TYPES)[number]),
      "Only PDF and DOCX files are supported"
    )
    .refine((f) => f.size <= 5 * 1024 * 1024, "File must be smaller than 5MB"),
});

export const step2Schema = z
  .object({
    jobDescription: z
      .string()
      .min(50, "Job description must be at least 50 characters")
      .max(5000, "Job description must be under 5000 characters"),
    userPrompt: z
      .string()
      .min(10, "Please describe what you want")
      .max(1000, "Prompt must be under 1000 characters"),
    aiProvider: z.enum(AI_PROVIDERS),
    apiKey: z.string().optional(),
  })
  .superRefine((data, ctx) => {
    if (!isPlatformGemini(data.aiProvider) && !data.apiKey?.trim()) {
      ctx.addIssue({
        code: z.ZodIssueCode.custom,
        path: ["apiKey"],
        message: `API key is required for ${data.aiProvider}`,
      });
    }
  });

export const step4Schema = z.object({
  fileName: z
    .string()
    .min(1, "File name is required")
    .max(100, "File name too long")
    .regex(
      /^[a-zA-Z0-9_\- ]+$/,
      "File name can only contain letters, numbers, spaces, hyphens, underscores"
    ),
});

export type Step1Values = z.infer<typeof step1Schema>;
export type Step2Values = z.infer<typeof step2Schema>;
export type Step4Values = z.infer<typeof step4Schema>;
