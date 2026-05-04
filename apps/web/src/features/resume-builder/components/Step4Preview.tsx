"use client";

import { useEffect, useRef, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { step4Schema, type Step4Values } from "../schemas/resumeBuilderSchema";
import { resumeApi } from "../api/resumeApi";
import type {
  GeneratedResume,
  PersonalProject,
  ResumeExtraSection,
} from "../types";
import { PlusIcon, Trash2Icon } from "lucide-react";
import {
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Separator } from "@/components/ui/separator";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import { useToast } from "@/hooks/useToast";
import { ResumeDocument } from "../template/ResumeDocument";

const PREVIEW_DEBOUNCE_MS = 650;
const PREVIEW_DOWNLOAD_STEM = "__print_preview__";

type Props = {
  resume: GeneratedResume;
  /** Server resume id — required so preview can run the same LaTeX pipeline as download. */
  resumeId: string;
  onResumeChange: (r: GeneratedResume) => void;
  onDownload: (fileName: string, resume: GeneratedResume) => Promise<void>;
  onBack: () => void;
  onReset: () => void;
  isLoading: boolean;
};

function normalizeResume(r: GeneratedResume): GeneratedResume {
  const x = JSON.parse(JSON.stringify(r)) as GeneratedResume;
  return {
    ...x,
    experience: x.experience ?? [],
    projects: x.projects ?? [],
    education: x.education ?? [],
    skills: x.skills ?? [],
    certifications: x.certifications ?? [],
    additional_sections: x.additional_sections ?? [],
  };
}

function emptyProject(): PersonalProject {
  return {
    name: "",
    role: "",
    start_date: "",
    end_date: "",
    url: "",
    technologies: [],
    bullets: [],
  };
}

function emptyExtraSection(): ResumeExtraSection {
  return { title: "", items: [] };
}

function useLaTeXPrintPreview(resume: GeneratedResume, resumeId: string) {
  const [url, setUrl] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const blobUrlRef = useRef<string | null>(null);

  useEffect(() => {
    return () => {
      if (blobUrlRef.current) {
        URL.revokeObjectURL(blobUrlRef.current);
        blobUrlRef.current = null;
      }
    };
  }, []);

  useEffect(() => {
    if (!resumeId) {
      if (blobUrlRef.current) {
        URL.revokeObjectURL(blobUrlRef.current);
        blobUrlRef.current = null;
      }
      setUrl(null);
      setError("Missing resume session — cannot render print preview.");
      setLoading(false);
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError(null);
    const timer = setTimeout(async () => {
      try {
        await resumeApi.updateResume(resumeId, resume);
        const blob = await resumeApi.downloadPdf(
          resumeId,
          PREVIEW_DOWNLOAD_STEM
        );
        if (cancelled) return;
        if (blobUrlRef.current) {
          URL.revokeObjectURL(blobUrlRef.current);
          blobUrlRef.current = null;
        }
        const next = URL.createObjectURL(blob);
        blobUrlRef.current = next;
        setUrl(next);
      } catch {
        if (cancelled) return;
        if (blobUrlRef.current) {
          URL.revokeObjectURL(blobUrlRef.current);
          blobUrlRef.current = null;
        }
        setUrl(null);
        setError(
          "Could not build print preview. Check the API is running and LaTeX is installed."
        );
      } finally {
        if (!cancelled) setLoading(false);
      }
    }, PREVIEW_DEBOUNCE_MS);
    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [resume, resumeId]);

  return { url, loading, error };
}

function LaTeXPreviewFrame({
  url,
  loading,
  error,
}: {
  url: string | null;
  loading: boolean;
  error: string | null;
}) {
  return (
    <div className="relative min-h-[min(85vh,900px)] w-full overflow-hidden rounded-lg border bg-white shadow-sm dark:bg-card">
      {error ? (
        <p className="p-4 text-sm text-destructive">{error}</p>
      ) : null}
      {loading ? (
        <div className="pointer-events-none absolute inset-0 z-10 flex items-center justify-center bg-background/70">
          <p className="text-sm text-muted-foreground">
            Updating print preview…
          </p>
        </div>
      ) : null}
      {url ? (
        <iframe
          title="LaTeX PDF preview (same as download)"
          src={`${url}#toolbar=0&navpanes=0`}
          className="h-[min(85vh,900px)] w-full border-0"
        />
      ) : !error && !loading ? (
        <p className="p-4 text-sm text-muted-foreground">
          Loading print preview…
        </p>
      ) : null}
    </div>
  );
}

export function Step4Preview({
  resume: initialResume,
  resumeId,
  onResumeChange,
  onDownload,
  onBack,
  onReset,
  isLoading,
}: Props) {
  const { success, error: toastError } = useToast();
  const [resume, setResume] = useState(() => normalizeResume(initialResume));

  const form = useForm<Step4Values>({
    resolver: zodResolver(step4Schema),
    defaultValues: { fileName: "tailored_resume" },
  });

  const printPreview = useLaTeXPrintPreview(resume, resumeId);

  const update = (next: GeneratedResume) => {
    setResume(next);
    onResumeChange(next);
  };

  const handleDownload = form.handleSubmit(async ({ fileName }) => {
    try {
      await onDownload(fileName, resume);
      success("PDF downloaded");
    } catch {
      toastError("Could not download PDF. Try again.");
    }
  });

  const useMarkdownFallback =
    Boolean(resume.raw_markdown) &&
    !resume.name?.trim() &&
    !resume.summary?.trim() &&
    !(resume.experience?.length ?? 0) &&
    !(resume.projects?.length ?? 0);

  if (useMarkdownFallback) {
    return (
      <Card className="w-full max-w-none">
        <CardHeader>
          <CardTitle>Preview</CardTitle>
          <p className="text-sm text-muted-foreground">
            Structured parsing fell back to markdown. Edit below before
            download. The frame shows the same LaTeX PDF as the download button.
          </p>
        </CardHeader>
        <CardContent className="space-y-6">
          <LaTeXPreviewFrame
            url={printPreview.url}
            loading={printPreview.loading}
            error={printPreview.error}
          />
          <Textarea
            className="min-h-[400px] font-mono text-sm"
            value={resume.raw_markdown}
            onChange={(e) =>
              update({ ...resume, raw_markdown: e.target.value })
            }
          />
        </CardContent>
        <CardFooter className="flex flex-wrap gap-2">
          <Button type="button" variant="outline" onClick={onBack}>
            Back
          </Button>
          <Button type="button" variant="outline" onClick={onReset}>
            Start over
          </Button>
          <Form {...form}>
            <form onSubmit={handleDownload} className="flex flex-wrap gap-2">
              <FormField
                control={form.control}
                name="fileName"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel className="sr-only">File name</FormLabel>
                    <FormControl>
                      <Input
                        placeholder="File name (without .pdf)"
                        disabled={isLoading}
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <Button type="submit" disabled={isLoading}>
                Download PDF
              </Button>
            </form>
          </Form>
        </CardFooter>
      </Card>
    );
  }

  return (
    <Card className="w-full max-w-none">
      <CardHeader className="px-0 sm:px-6">
        <CardTitle>Preview and edit</CardTitle>
        <p className="text-sm text-muted-foreground">
          The left panel is the <strong>exact LaTeX PDF</strong> produced by the
          server (same pipeline as <strong>Download PDF</strong>). It refreshes
          shortly after you stop typing.
        </p>
      </CardHeader>
      <CardContent className="space-y-6 px-0 sm:px-6">
        <div className="grid w-full gap-8 lg:grid-cols-2 lg:items-start xl:gap-10">
          <aside className="min-w-0 lg:sticky lg:top-4">
            <LaTeXPreviewFrame
              url={printPreview.url}
              loading={printPreview.loading}
              error={printPreview.error}
            />
          </aside>
          <div className="min-w-0 space-y-6">
        <section className="space-y-2">
          <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            Header
          </label>
          <Input
            value={resume.name}
            onChange={(e) => update({ ...resume, name: e.target.value })}
            placeholder="Name"
          />
          <div className="grid gap-2 sm:grid-cols-2">
            <Input
              value={resume.email}
              onChange={(e) => update({ ...resume, email: e.target.value })}
              placeholder="Email"
            />
            <Input
              value={resume.phone}
              onChange={(e) => update({ ...resume, phone: e.target.value })}
              placeholder="Phone"
            />
          </div>
          <Input
            value={resume.location}
            onChange={(e) => update({ ...resume, location: e.target.value })}
            placeholder="Location"
          />
        </section>
        <Separator />
        <section className="space-y-2">
          <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            Summary
          </label>
          <Textarea
            value={resume.summary}
            onChange={(e) => update({ ...resume, summary: e.target.value })}
            className="min-h-[100px]"
          />
        </section>
        <Separator />
        <section className="space-y-3">
          <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            Experience
          </label>
          {(resume.experience ?? []).map((exp, i) => (
            <div key={i} className="rounded-lg border p-3 space-y-2">
              <div className="grid gap-2 sm:grid-cols-2">
                <Input
                  value={exp.company}
                  onChange={(e) => {
                    const experience = [...resume.experience];
                    experience[i] = {
                      ...exp,
                      company: e.target.value,
                    };
                    update({ ...resume, experience });
                  }}
                  placeholder="Company"
                />
                <Input
                  value={exp.role}
                  onChange={(e) => {
                    const experience = [...resume.experience];
                    experience[i] = { ...exp, role: e.target.value };
                    update({ ...resume, experience });
                  }}
                  placeholder="Role"
                />
              </div>
              <div className="grid gap-2 sm:grid-cols-2">
                <Input
                  value={exp.start_date}
                  onChange={(e) => {
                    const experience = [...resume.experience];
                    experience[i] = {
                      ...exp,
                      start_date: e.target.value,
                    };
                    update({ ...resume, experience });
                  }}
                  placeholder="Start (MMM YYYY)"
                />
                <Input
                  value={exp.end_date}
                  onChange={(e) => {
                    const experience = [...resume.experience];
                    experience[i] = { ...exp, end_date: e.target.value };
                    update({ ...resume, experience });
                  }}
                  placeholder="End"
                />
              </div>
              <Textarea
                value={exp.bullets.join("\n")}
                onChange={(e) => {
                  const experience = [...resume.experience];
                  experience[i] = {
                    ...exp,
                    bullets: e.target.value
                      .split("\n")
                      .map((b) => b.trim())
                      .filter(Boolean),
                  };
                  update({ ...resume, experience });
                }}
                placeholder="One bullet per line"
                className="min-h-[80px] font-mono text-sm"
              />
            </div>
          ))}
        </section>
        <Separator />
        <section className="space-y-3">
          <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
            <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
              Projects (personal / side / open source)
            </label>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() =>
                update({
                  ...resume,
                  projects: [...(resume.projects ?? []), emptyProject()],
                })
              }
            >
              <PlusIcon className="size-4" />
              Add project
            </Button>
          </div>
          {(resume.projects ?? []).map((proj, i) => (
            <div key={i} className="relative space-y-2 rounded-lg border p-3">
              <Button
                type="button"
                variant="ghost"
                size="icon"
                className="absolute right-1 top-1 size-8 text-muted-foreground"
                aria-label="Remove project"
                onClick={() => {
                  const projects = [...(resume.projects ?? [])];
                  projects.splice(i, 1);
                  update({ ...resume, projects });
                }}
              >
                <Trash2Icon className="size-4" />
              </Button>
              <div className="grid gap-2 pr-8 sm:grid-cols-2">
                <Input
                  value={proj.name}
                  onChange={(e) => {
                    const projects = [...(resume.projects ?? [])];
                    projects[i] = { ...proj, name: e.target.value };
                    update({ ...resume, projects });
                  }}
                  placeholder="Project name"
                />
                <Input
                  value={proj.role ?? ""}
                  onChange={(e) => {
                    const projects = [...(resume.projects ?? [])];
                    projects[i] = { ...proj, role: e.target.value };
                    update({ ...resume, projects });
                  }}
                  placeholder="Your role (optional)"
                />
              </div>
              <div className="grid gap-2 sm:grid-cols-2">
                <Input
                  value={proj.start_date ?? ""}
                  onChange={(e) => {
                    const projects = [...(resume.projects ?? [])];
                    projects[i] = { ...proj, start_date: e.target.value };
                    update({ ...resume, projects });
                  }}
                  placeholder="Start"
                />
                <Input
                  value={proj.end_date ?? ""}
                  onChange={(e) => {
                    const projects = [...(resume.projects ?? [])];
                    projects[i] = { ...proj, end_date: e.target.value };
                    update({ ...resume, projects });
                  }}
                  placeholder="End"
                />
              </div>
              <Input
                value={proj.url ?? ""}
                onChange={(e) => {
                  const projects = [...(resume.projects ?? [])];
                  projects[i] = { ...proj, url: e.target.value };
                  update({ ...resume, projects });
                }}
                placeholder="URL (repo, demo, …)"
              />
              <Input
                value={(proj.technologies ?? []).join(", ")}
                onChange={(e) => {
                  const projects = [...(resume.projects ?? [])];
                  projects[i] = {
                    ...proj,
                    technologies: e.target.value
                      .split(",")
                      .map((t) => t.trim())
                      .filter(Boolean),
                  };
                  update({ ...resume, projects });
                }}
                placeholder="Tech stack (comma-separated)"
              />
              <Textarea
                value={(proj.bullets ?? []).join("\n")}
                onChange={(e) => {
                  const projects = [...(resume.projects ?? [])];
                  projects[i] = {
                    ...proj,
                    bullets: e.target.value
                      .split("\n")
                      .map((b) => b.trim())
                      .filter(Boolean),
                  };
                  update({ ...resume, projects });
                }}
                placeholder="Bullets (one per line)"
                className="min-h-[72px] font-mono text-sm"
              />
            </div>
          ))}
        </section>
        <Separator />
        <section className="space-y-3">
          <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            Education
          </label>
          {(resume.education ?? []).map((ed, i) => (
            <div key={i} className="grid gap-2 sm:grid-cols-2 rounded-lg border p-3">
              <Input
                value={ed.institution}
                onChange={(e) => {
                  const education = [...resume.education];
                  education[i] = { ...ed, institution: e.target.value };
                  update({ ...resume, education });
                }}
                placeholder="Institution"
              />
              <Input
                value={ed.degree}
                onChange={(e) => {
                  const education = [...resume.education];
                  education[i] = { ...ed, degree: e.target.value };
                  update({ ...resume, education });
                }}
                placeholder="Degree"
              />
              <Input
                value={ed.field}
                onChange={(e) => {
                  const education = [...resume.education];
                  education[i] = { ...ed, field: e.target.value };
                  update({ ...resume, education });
                }}
                placeholder="Field"
              />
              <Input
                value={ed.graduation_year}
                onChange={(e) => {
                  const education = [...resume.education];
                  education[i] = {
                    ...ed,
                    graduation_year: e.target.value,
                  };
                  update({ ...resume, education });
                }}
                placeholder="Year"
              />
            </div>
          ))}
        </section>
        <Separator />
        <section className="space-y-2">
          <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            Certifications (comma-separated)
          </label>
          <Input
            value={(resume.certifications ?? []).join(", ")}
            onChange={(e) =>
              update({
                ...resume,
                certifications: e.target.value
                  .split(",")
                  .map((s) => s.trim())
                  .filter(Boolean),
              })
            }
            placeholder="AWS SAA, CKA, …"
          />
        </section>
        <Separator />
        <section className="space-y-2">
          <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
            Skills (comma-separated)
          </label>
          <Input
            value={(resume.skills ?? []).join(", ")}
            onChange={(e) =>
              update({
                ...resume,
                skills: e.target.value
                  .split(",")
                  .map((s) => s.trim())
                  .filter(Boolean),
              })
            }
          />
        </section>
        <Separator />
        <section className="space-y-3">
          <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
            <label className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
              Custom sections (awards, publications, volunteer, languages, …)
            </label>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() =>
                update({
                  ...resume,
                  additional_sections: [
                    ...(resume.additional_sections ?? []),
                    emptyExtraSection(),
                  ],
                })
              }
            >
              <PlusIcon className="size-4" />
              Add section
            </Button>
          </div>
          {(resume.additional_sections ?? []).map((sec, i) => (
            <div key={i} className="relative space-y-2 rounded-lg border p-3">
              <Button
                type="button"
                variant="ghost"
                size="icon"
                className="absolute right-1 top-1 size-8 text-muted-foreground"
                aria-label="Remove section"
                onClick={() => {
                  const additional_sections = [
                    ...(resume.additional_sections ?? []),
                  ];
                  additional_sections.splice(i, 1);
                  update({ ...resume, additional_sections });
                }}
              >
                <Trash2Icon className="size-4" />
              </Button>
              <Input
                className="pr-10"
                value={sec.title}
                onChange={(e) => {
                  const additional_sections = [
                    ...(resume.additional_sections ?? []),
                  ];
                  additional_sections[i] = {
                    ...sec,
                    title: e.target.value,
                  };
                  update({ ...resume, additional_sections });
                }}
                placeholder="Section title (e.g. Awards)"
              />
              <Textarea
                value={(sec.items ?? []).join("\n")}
                onChange={(e) => {
                  const additional_sections = [
                    ...(resume.additional_sections ?? []),
                  ];
                  additional_sections[i] = {
                    ...sec,
                    items: e.target.value
                      .split("\n")
                      .map((line) => line.trim())
                      .filter(Boolean),
                  };
                  update({ ...resume, additional_sections });
                }}
                placeholder="One bullet per line"
                className="min-h-[80px] font-mono text-sm"
              />
            </div>
          ))}
        </section>
          </div>
        </div>
      </CardContent>
      <CardFooter className="flex flex-col gap-4 px-0 sm:px-6 sm:flex-row sm:items-end">
        <Form {...form}>
          <form
            onSubmit={handleDownload}
            className="flex w-full flex-col gap-3 sm:flex-row sm:items-end"
          >
            <FormField
              control={form.control}
              name="fileName"
              render={({ field }) => (
                <FormItem className="flex-1">
                  <FormLabel>PDF file name</FormLabel>
                  <FormControl>
                    <Input
                      placeholder="my_resume"
                      disabled={isLoading}
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <div className="flex flex-wrap gap-2">
              <Button type="button" variant="outline" onClick={onBack}>
                Back
              </Button>
              <Button type="button" variant="outline" onClick={onReset}>
                Start over
              </Button>
              <Button type="submit" variant="outline" disabled={isLoading}>
                Download PDF
              </Button>
            </div>
          </form>
        </Form>
      </CardFooter>
    </Card>
  );
}
