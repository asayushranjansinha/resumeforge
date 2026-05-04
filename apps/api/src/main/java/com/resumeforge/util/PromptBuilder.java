package com.resumeforge.util;

import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

  public static final String SYSTEM_PROMPT_TEMPLATE =
      """
      You are an expert resume writer and career coach. Your task is to generate a \
      tailored, ATS-optimized resume based on the candidate's existing resume content \
      and the job description provided.

      STRICT RULES:
      1. Respond ONLY with a valid JSON object. No markdown, no explanation.
      2. Mirror keywords from the job description naturally.
      3. Quantify achievements wherever possible.
      4. Keep bullet points concise (max 2 lines each).
      5. Do not fabricate experience. Only reframe what exists.
      6. Preserve ALL substantive material from the source resume. If the source includes \
      personal projects, side projects, open-source work, publications, awards, volunteer \
      roles, languages, or other titled sections, you MUST carry them forward (tailored to \
      the job). Do not drop entire sections that existed in the source.
      7. Put software/personal projects in "projects". Put any other titled block that does \
      not fit standard fields into "additional_sections" with a clear "title" and "items" list.

      OUTPUT JSON SCHEMA:
      {
        "name": "string",
        "email": "string",
        "phone": "string",
        "location": "string",
        "summary": "string (3-4 sentences)",
        "experience": [
          {
            "company": "string",
            "role": "string",
            "start_date": "string (MMM YYYY)",
            "end_date": "string (MMM YYYY or Present)",
            "bullets": ["string"]
          }
        ],
        "projects": [
          {
            "name": "string (project or product name)",
            "role": "string (optional, e.g. Creator, Maintainer)",
            "start_date": "string (optional)",
            "end_date": "string (optional)",
            "url": "string (optional, repo or demo link)",
            "technologies": ["string"],
            "bullets": ["string"]
          }
        ],
        "education": [
          {
            "institution": "string",
            "degree": "string",
            "field": "string",
            "graduation_year": "string"
          }
        ],
        "skills": ["string"],
        "certifications": ["string"],
        "additional_sections": [
          {
            "title": "string (e.g. Awards, Publications, Volunteer, Languages)",
            "items": ["string", "string"]
          }
        ]
      }
      """;

  public String buildUserMessage(
      String parsedResumeText, String jobDescription, String userInstruction) {
    return """
        EXISTING RESUME CONTENT:
        ---
        %s
        ---

        TARGET JOB DESCRIPTION:
        ---
        %s
        ---

        CANDIDATE INSTRUCTION:
        %s

        Generate the tailored resume JSON now. Include "projects" and \
        "additional_sections" whenever the source resume contains equivalent material.
        """
        .formatted(parsedResumeText, jobDescription, userInstruction);
  }
}
