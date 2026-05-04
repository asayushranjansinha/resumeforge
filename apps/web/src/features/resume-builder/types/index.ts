import type { AIProvider } from "../schemas/resumeBuilderSchema";

export type WizardStep = 1 | 2 | 3 | 4;

export interface WizardState {
  currentStep: WizardStep;
  resumeFile: File | null;
  jobDescription: string;
  userPrompt: string;
  aiProvider: AIProvider;
  apiKey: string;
  sessionId: string | null;
  generatedResumeId: string | null;
  generatedResumeContent: GeneratedResume | null;
  isLoading: boolean;
  error: string | null;
}

export interface GeneratedResume {
  name: string;
  email: string;
  phone: string;
  location: string;
  summary: string;
  experience: WorkExperience[];
  /** Personal / side projects — preserved from source and AI-tailored */
  projects: PersonalProject[];
  education: Education[];
  skills: string[];
  certifications?: string[];
  /** Awards, publications, volunteer, languages, etc. */
  additional_sections: ResumeExtraSection[];
  raw_markdown?: string;
}

export interface PersonalProject {
  name: string;
  role?: string;
  start_date?: string;
  end_date?: string;
  url?: string;
  technologies: string[];
  bullets: string[];
}

export interface ResumeExtraSection {
  title: string;
  items: string[];
}

export interface WorkExperience {
  company: string;
  role: string;
  start_date: string;
  end_date: string;
  bullets: string[];
}

export interface Education {
  institution: string;
  degree: string;
  field: string;
  graduation_year: string;
}

export interface UploadResumeResponse {
  session_id: string;
  file_name: string;
  parsed_text_preview: string;
}

export interface GenerateResumeRequest {
  session_id: string;
  job_description: string;
  user_prompt: string;
  ai_provider: AIProvider;
  api_key?: string;
}

export interface GenerateResumeResponse {
  resume_id: string;
  resume: GeneratedResume;
  provider_used: string;
  tokens_used?: number;
}
