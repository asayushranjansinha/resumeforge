# ResumeForge

AI-powered resume builder: upload a PDF or DOCX resume, add a job description and instructions, choose an AI provider, then preview and download a tailored PDF.

## Structure

- `apps/web` — Next.js (App Router), TypeScript, Tailwind, shadcn/ui
- `apps/api` — Java 21, Spring Boot 3.x, Maven

## Prerequisites

- Node.js 20+
- Java 21 and Maven 3.9+
- Optional: Docker

## Local development

### Backend

```bash
cd apps/api
cp ../../.env.example ../../.env   # optional: set GEMINI_API_KEY in .env at repo root or export it
export GEMINI_API_KEY=your_key       # required for free Gemini tier
mvn spring-boot:run
```

API base URL: `http://localhost:8080/api/v1`

### Frontend

```bash
cd apps/web
cp .env.example .env.local           # adjust NEXT_PUBLIC_API_BASE_URL if needed
npm install
npm run dev
```

Open `http://localhost:3000` (redirects to `/builder`).

### Health

- Backend: `GET http://localhost:8080/api/v1/health`

### API (summary)

- `POST /api/v1/resume/upload` — multipart file
- `POST /api/v1/resume/generate` — JSON body (`session_id`, `job_description`, `user_prompt`, `ai_provider`, optional `api_key`). For Gemini use `gemini_lite` (Gemini 3.1 Flash-Lite, default/cost-efficient) or `gemini_flash` (Gemini 3 Flash, faster). Override models via `app.llm.gemini.model-lite` / `model-flash` in `application.yml` or env `APP_LLM_GEMINI_MODEL_LITE` / `APP_LLM_GEMINI_MODEL_FLASH`.
- `PUT /api/v1/resume` — persist edited resume JSON before PDF download (`resume_id`, `resume`)
- `GET /api/v1/resume/download?resume_id=&file_name=` — PDF bytes

### Custom resume look (template)

The step-4 **template preview** is driven by [`ResumeDocument.tsx`](apps/web/src/features/resume-builder/template/ResumeDocument.tsx) and [`resume-document.css`](apps/web/src/features/resume-builder/template/resume-document.css). Edit those files (or copy styles from your own HTML into the CSS) so layout stays fixed while text updates from the form. **Save as PDF (template)** uses the browser print dialog so the PDF matches the preview. See [`docs/resume-template/README.md`](docs/resume-template/README.md).

### Resume sections (AI + editor)

Generated JSON includes **experience**, **projects** (personal / side / open source), **education**, **skills**, **certifications**, and **additional_sections** (any extra titled block: awards, publications, volunteer work, languages, etc.). The model is instructed **not to drop** material that exists in your uploaded resume. You can add or edit projects and custom sections in step 4 before download.

### PDF download (why two requests?)

1. **`PUT /api/v1/resume`** — Pushes the **current edited** resume from the browser so the server PDF matches what you see after inline edits.
2. **`GET /api/v1/resume/download`** — Returns the PDF bytes.

The browser may also show an **`OPTIONS`** request first; that is the CORS **preflight** for `PUT`. It fails with **403** if the API CORS config does not list **`PUT`** in allowed methods (see [`CorsConfig.java`](apps/api/src/main/java/com/resumeforge/config/CorsConfig.java)).

## Docker

```bash
cp .env.example .env
# set GEMINI_API_KEY in .env
docker compose up --build
```

The web app calls the API at `http://localhost:8080/api/v1` from the browser (host machine), matching published ports.

## Environment variables

See [.env.example](.env.example).
