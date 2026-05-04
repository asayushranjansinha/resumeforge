# Custom resume template (same layout, new text)

ResumeForge renders your data in a **single React component** plus one **CSS file**. The on-screen preview and **Save as PDF (template)** (browser print) use the same markup and styles, so what you see is what you print.

## Where to edit

| Piece | Path |
|--------|------|
| HTML structure (sections, order) | [`apps/web/src/features/resume-builder/template/ResumeDocument.tsx`](../../apps/web/src/features/resume-builder/template/ResumeDocument.tsx) |
| Fonts, colors, spacing, print rules | [`apps/web/src/features/resume-builder/template/resume-document.css`](../../apps/web/src/features/resume-builder/template/resume-document.css) |

You can keep copies of your experiments here under `docs/resume-template/` (e.g. `my-notes.css`) and paste the final rules into `resume-document.css`.

## Workflow

1. **Match your Word/Google Doc layout**  
   Adjust `resume-document.css`: margins, font family, heading sizes, section rules, two-column tricks (e.g. use CSS grid on `.resume-document` if needed).

2. **Reorder or rename sections**  
   Edit `ResumeDocument.tsx` (e.g. move Projects above Experience). All text comes from `GeneratedResume` props — do not hard-code personal strings.

3. **Optional: extra wrappers**  
   Add divs with classes around blocks in `ResumeDocument.tsx`, then style those classes in `resume-document.css`.

## PDF options

- **Template PDF (recommended for custom layout)**  
  In step 4, use **Save as PDF (template)**. This uses the browser print dialog on the preview; choose “Save as PDF”. Layout matches `ResumeDocument` + `resume-document.css`.

- **Server PDF**  
  **Download PDF (simple)** still uses the Java/iText layout (basic). Use it only if you need a server-generated file without opening the print dialog.

## Data fields available in `ResumeDocument`

- `name`, `email`, `phone`, `location`, `summary`
- `experience[]`: `company`, `role`, `start_date`, `end_date`, `bullets[]`
- `projects[]`: `name`, `role`, `start_date`, `end_date`, `url`, `technologies[]`, `bullets[]`
- `education[]`: `institution`, `degree`, `field`, `graduation_year`
- `skills[]`, `certifications[]`
- `additional_sections[]`: `title`, `items[]`

If you need a new field end-to-end, add it to the shared types, backend `GeneratedResume`, prompt schema, and then render it in `ResumeDocument.tsx`.
