import { apiClient } from "@/lib/api-client";
import type {
  UploadResumeResponse,
  GenerateResumeRequest,
  GenerateResumeResponse,
  GeneratedResume,
} from "../types";

export const resumeApi = {
  uploadResume: async (file: File): Promise<UploadResumeResponse> => {
    const formData = new FormData();
    formData.append("file", file);
    const { data } = await apiClient.post<UploadResumeResponse>(
      "/resume/upload",
      formData,
      { headers: { "Content-Type": "multipart/form-data" } }
    );
    return data;
  },

  generateResume: async (
    req: GenerateResumeRequest,
    signal?: AbortSignal
  ): Promise<GenerateResumeResponse> => {
    const { data } = await apiClient.post<GenerateResumeResponse>(
      "/resume/generate",
      req,
      { signal }
    );
    return data;
  },

  updateResume: async (
    resumeId: string,
    resume: GeneratedResume
  ): Promise<void> => {
    await apiClient.put("/resume", {
      resume_id: resumeId,
      resume,
    });
  },

  downloadPdf: async (
    resumeId: string,
    fileName: string
  ): Promise<Blob> => {
    const { data } = await apiClient.get<Blob>("/resume/download", {
      params: { resume_id: resumeId, file_name: fileName },
      responseType: "blob",
    });
    return data;
  },
};
