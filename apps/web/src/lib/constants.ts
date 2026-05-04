export const APP_NAME =
  process.env.NEXT_PUBLIC_APP_NAME ?? "ResumeForge";

export const FREE_PROVIDER_LABEL =
  process.env.NEXT_PUBLIC_FREE_PROVIDER ?? "gemini_lite";

export const MAX_RESUME_FILE_BYTES = 5 * 1024 * 1024;

export const AI_PROVIDER_LABELS: Record<string, string> = {
  gemini_lite: "Gemini 3.1 Flash-Lite (cost-efficient)",
  gemini_flash: "Gemini 3 Flash (fast)",
  claude: "Claude",
  openai: "OpenAI",
};
