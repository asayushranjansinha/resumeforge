package com.resumeforge.service;

import com.resumeforge.config.AppProperties;
import com.resumeforge.exception.PdfGenerationException;
import com.resumeforge.exception.ResumeForgeException;
import com.resumeforge.model.Education;
import com.resumeforge.model.GeneratedResume;
import com.resumeforge.model.PersonalProject;
import com.resumeforge.model.ResumeExtraSection;
import com.resumeforge.model.WorkExperience;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Builds a .tex file from {@link GeneratedResume} using the exact preamble and macros in
 * {@code classpath:latex/resume-template.tex}, then runs {@code pdflatex} to produce the PDF.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LatexResumeExportService {

  private static final String TEMPLATE_PATH = "latex/resume-template.tex";
  /** Vendored CTAN {@code fullpage.sty} so TeX Live Basic can compile the Overleaf-identical template. */
  private static final String FULLPAGE_STY_PATH = "latex/fullpage.sty";

  private static final String JOB_TEX = "resume.tex";

  private final AppProperties appProperties;
  private final LatexTemplateService latexTemplateService;

  public byte[] export(GeneratedResume resume) {
    Path workDir = null;
    try {
      workDir = Files.createTempDirectory("resumeforge_");
      copyClasspathResourceToFile(FULLPAGE_STY_PATH, workDir.resolve("fullpage.sty"));
      Path texFile = workDir.resolve(JOB_TEX);
      Files.writeString(texFile, buildTexDocument(resume), StandardCharsets.UTF_8);
      log.info("Generated .tex file at: {}", texFile.toAbsolutePath());
      log.debug("Full .tex content:\n{}", Files.readString(texFile, StandardCharsets.UTF_8));

      AppProperties.Latex cfg = appProperties.getLatex();
      String pdflatexBinary = resolveLatexBinary(cfg.getBinary());
      String configured = cfg.getBinary() != null ? cfg.getBinary().trim() : "pdflatex";
      if (!pdflatexBinary.equals(configured)) {
        log.info("LaTeX: using {} (app.latex.binary was '{}')", pdflatexBinary, configured);
      }

      runPdfLatex(pdflatexBinary, workDir, texFile);
      runPdfLatex(pdflatexBinary, workDir, texFile);

      Path pdf = workDir.resolve("resume.pdf");
      if (!Files.exists(pdf)) {
        throw new ResumeForgeException(
            HttpStatus.SERVICE_UNAVAILABLE,
            "LATEX_NO_PDF",
            "pdflatex did not produce resume.pdf. Check server logs.");
      }
      return Files.readAllBytes(pdf);
    } catch (ResumeForgeException e) {
      throw e;
    } catch (PdfGenerationException e) {
      throw e;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ResumeForgeException(
          HttpStatus.SERVICE_UNAVAILABLE, "LATEX_INTERRUPTED", "PDF export was interrupted.");
    } catch (IOException e) {
      log.error("LaTeX I/O error", e);
      String hint =
          " Install MacTeX or BasicTeX (https://tug.org/mactex/), or set app.latex.binary to the full path to pdflatex (e.g. /Library/TeX/texbin/pdflatex).";
      throw new ResumeForgeException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "LATEX_IO_ERROR",
          "Could not run LaTeX: " + e.getMessage() + hint);
    } finally {
      if (workDir != null) {
        try (Stream<Path> walk = Files.walk(workDir)) {
          walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (IOException e) {
          log.warn("Could not clean up temp dir: {}", workDir, e);
        }
      }
    }
  }

  private String buildTexDocument(GeneratedResume resume) throws IOException {
    String preambleThroughBegin = loadPreambleThroughBeginDocument();
    StringBuilder sb = new StringBuilder(preambleThroughBegin.length() + 4000);
    sb.append(preambleThroughBegin);
    if (isMarkdownFallback(resume)) {
      sb.append("% raw markdown fallback\n\\begin{verbatim}\n");
      sb.append(sanitizeVerbatim(resume.getRawMarkdown()));
      sb.append("\n\\end{verbatim}\n\n");
    } else {
      appendHeading(sb, resume);
      appendSummary(sb, resume);
      appendExperience(sb, resume);
      appendProjects(sb, resume);
      appendEducation(sb, resume);
      appendCertifications(sb, resume);
      appendSkills(sb, resume);
      appendAdditionalSections(sb, resume);
    }
    sb.append("\n\\end{document}\n");
    return sb.toString();
  }

  private static boolean isMarkdownFallback(GeneratedResume resume) {
    return StringUtils.hasText(resume.getRawMarkdown())
        && !StringUtils.hasText(resume.getName())
        && resume.getExperience().isEmpty()
        && resume.getProjects().isEmpty()
        && (resume.getAdditionalSections() == null || resume.getAdditionalSections().isEmpty());
  }

  private String loadPreambleThroughBeginDocument() throws IOException {
    ClassPathResource res = new ClassPathResource(TEMPLATE_PATH);
    String full;
    try (InputStream in = res.getInputStream()) {
      full = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    String marker = "\\begin{document}";
    int i = full.indexOf(marker);
    if (i < 0) {
      throw new IOException("Template missing \\begin{document}: " + TEMPLATE_PATH);
    }
    return full.substring(0, i + marker.length()) + "\n";
  }

  private void appendHeading(StringBuilder sb, GeneratedResume r) {
    sb.append("%----------HEADING-----------------\n");
    sb.append("\\begin{tabular*}{\\textwidth}{l@{\\extracolsep{\\fill}}r}\n");
    sb.append("  \\textbf{{\\LARGE ");
    sb.append(latexTemplateService.escapeLatex(r.getName()));
    sb.append("}}");
    sb.append(" & ");
    if (StringUtils.hasText(r.getEmail())) {
      String em = r.getEmail().trim();
      sb.append("Email: \\href{mailto:")
          .append(latexTemplateService.escapeLatex(em))
          .append("}{")
          .append(latexTemplateService.escapeLatex(em))
          .append("}");
    }
    sb.append("\\\\\n  ");
    sb.append(
        latexTemplateService.escapeLatex(
            StringUtils.hasText(r.getLocation()) ? r.getLocation() : ""));
    sb.append(" & ");
    if (StringUtils.hasText(r.getPhone())) {
      sb.append("Mobile:~~~").append(latexTemplateService.escapeLatex(r.getPhone().trim()));
    }
    sb.append("\\\\\n\\end{tabular*}\n\n");
  }

  private void appendSummary(StringBuilder sb, GeneratedResume r) {
    if (!StringUtils.hasText(r.getSummary())) {
      return;
    }
    sb.append("\\section{Summary}\n{\\small\n");
    sb.append(latexTemplateService.escapeLatex(r.getSummary().trim()));
    sb.append("\\par}\n\\vspace{-5pt}\n\n");
  }

  private void appendExperience(StringBuilder sb, GeneratedResume r) {
    if (r.getExperience() == null || r.getExperience().isEmpty()) {
      return;
    }
    sb.append("\\section{Experience}\n  \\resumeSubHeadingListStart\n");
    for (WorkExperience w : r.getExperience()) {
      String dates = joinDatesTex(w.getStartDate(), w.getEndDate());
      sb.append("    \\resumeSubheading{")
          .append(latexTemplateService.escapeLatex(nullToEmpty(w.getCompany())))
          .append("}{\\mbox{}}{")
          .append(latexTemplateService.escapeLatex(nullToEmpty(w.getRole())))
          .append("}{")
          .append(latexTemplateService.escapeLatex(dates))
          .append("}\n");
      if (w.getBullets() != null && !w.getBullets().isEmpty()) {
        sb.append("    \\resumeItemListStart\n");
        for (String b : w.getBullets()) {
          if (StringUtils.hasText(b)) {
            sb.append("        \\resumeItemWithoutTitle{")
                .append(latexTemplateService.escapeLatex(b.trim()))
                .append("}\n");
          }
        }
        sb.append("    \\resumeItemListEnd\n");
      }
      sb.append("\\vspace{9pt}\n");
    }
    sb.append("  \\resumeSubHeadingListEnd\n\n");
  }

  private void appendProjects(StringBuilder sb, GeneratedResume r) {
    if (r.getProjects() == null || r.getProjects().isEmpty()) {
      return;
    }
    sb.append("\\vspace{-5pt}\n\\section{Projects}\n\\resumeSubHeadingListStart\n");
    for (PersonalProject p : r.getProjects()) {
      String dates = joinDatesTex(p.getStartDate(), p.getEndDate());
      String techJoined =
          p.getTechnologies() == null || p.getTechnologies().isEmpty()
              ? ""
              : p.getTechnologies().stream()
                  .filter(StringUtils::hasText)
                  .map(String::trim)
                  .map(latexTemplateService::escapeLatex)
                  .collect(Collectors.joining(", "));
      String roleEsc =
          StringUtils.hasText(p.getRole())
              ? latexTemplateService.escapeLatex(p.getRole().trim())
              : "";
      String paren =
          Stream.of(
                  StringUtils.hasText(roleEsc) ? roleEsc : null,
                  StringUtils.hasText(techJoined) ? techJoined : null,
                  StringUtils.hasText(dates) ? dates : null)
              .filter(Objects::nonNull)
              .collect(Collectors.joining(", "));
      String nameEsc = latexTemplateService.escapeLatex(nullToEmpty(p.getName()).trim());
      String title =
          StringUtils.hasText(paren) ? nameEsc + " (" + paren + ")" : nameEsc;
      String body =
          Stream.concat(
                  p.getBullets() != null ? p.getBullets().stream() : Stream.<String>empty(),
                  Stream.ofNullable(p.getUrl()))
              .filter(StringUtils::hasText)
              .map(String::trim)
              .map(latexTemplateService::escapeLatex)
              .collect(Collectors.joining(" "));
      sb.append("\\resumeSubItem{")
          .append(title)
          .append("}{")
          .append(body)
          .append("}\n\\vspace{2pt}\n");
    }
    sb.append("\\resumeSubHeadingListEnd\n\\vspace{-5pt}\n\n");
  }

  private void appendEducation(StringBuilder sb, GeneratedResume r) {
    if (r.getEducation() == null || r.getEducation().isEmpty()) {
      return;
    }
    sb.append("\\section{Education}\n  \\resumeSubHeadingListStart\n");
    for (Education e : r.getEducation()) {
      String degreeField =
          Stream.of(e.getDegree(), e.getField())
              .filter(StringUtils::hasText)
              .map(s -> latexTemplateService.escapeLatex(s.trim()))
              .collect(Collectors.joining(", "));
      sb.append("    \\resumeSubheading{")
          .append(latexTemplateService.escapeLatex(nullToEmpty(e.getInstitution())))
          .append("}{\\mbox{}}{")
          .append(degreeField)
          .append("}{")
          .append(latexTemplateService.escapeLatex(nullToEmpty(e.getGraduationYear())))
          .append("}\n");
    }
    sb.append("  \\resumeSubHeadingListEnd\n\n");
  }

  private void appendCertifications(StringBuilder sb, GeneratedResume r) {
    if (r.getCertifications() == null || r.getCertifications().isEmpty()) {
      return;
    }
    sb.append("\\section{Certifications}\n\\begin{description}[font=$\\bullet$]\n");
    for (String c : r.getCertifications()) {
      if (StringUtils.hasText(c)) {
        sb.append("\\item {")
            .append(latexTemplateService.escapeLatex(c.trim()))
            .append("}\n\\vspace{-5pt}\n");
      }
    }
    sb.append("\\end{description}\n\n");
  }

  private void appendSkills(StringBuilder sb, GeneratedResume r) {
    if (r.getSkills() == null || r.getSkills().isEmpty()) {
      return;
    }
    String joined =
        r.getSkills().stream()
            .filter(StringUtils::hasText)
            .map(s -> latexTemplateService.escapeLatex(s.trim()))
            .collect(Collectors.joining(", "));
    sb.append("\\section{Skills Summary}\n\\resumeSubHeadingListStart\n");
    sb.append("\\resumeSubItem{Skills}{").append(joined).append("}\n");
    sb.append("\\resumeSubHeadingListEnd\n\\vspace{-5pt}\n\n");
  }

  private void appendAdditionalSections(StringBuilder sb, GeneratedResume r) {
    if (r.getAdditionalSections() == null) {
      return;
    }
    for (ResumeExtraSection sec : r.getAdditionalSections()) {
      if (!StringUtils.hasText(sec.getTitle()) || sec.getItems() == null) {
        continue;
      }
      sb.append("\\section{")
          .append(latexTemplateService.escapeLatex(sec.getTitle().trim()))
          .append("}\n\\begin{description}[font=$\\bullet$]\n");
      for (String item : sec.getItems()) {
        if (StringUtils.hasText(item)) {
          sb.append("\\item {")
              .append(latexTemplateService.escapeLatex(item.trim()))
              .append("}\n\\vspace{-5pt}\n");
        }
      }
      sb.append("\\end{description}\n\\vspace{-5pt}\n\n");
    }
  }

  private String joinDatesTex(String start, String end) {
    return Stream.of(start, end)
        .filter(StringUtils::hasText)
        .map(String::trim)
        .map(latexTemplateService::escapeLatex)
        .collect(Collectors.joining(" - "));
  }

  private static String nullToEmpty(String s) {
    return s != null ? s : "";
  }

  private static String sanitizeVerbatim(String md) {
    if (md == null) {
      return "";
    }
    return md.replace("\\end{verbatim}", "\\end{verbatimX}");
  }

  private static void copyClasspathResourceToFile(String classpathLocation, Path dest)
      throws IOException {
    ClassPathResource res = new ClassPathResource(classpathLocation);
    if (!res.exists()) {
      throw new IOException("Missing classpath resource: " + classpathLocation);
    }
    try (InputStream in = res.getInputStream()) {
      Files.copy(in, dest);
    }
  }

  /**
   * Resolves {@code app.latex.binary} to an executable path. macOS GUI/IDE launches often omit
   * MacTeX/Homebrew from PATH; we fall back to common install locations.
   */
  static String resolveLatexBinary(String configured) {
    String bin = StringUtils.hasText(configured) ? configured.trim() : "pdflatex";
    if (bin.contains("/")) {
      Path explicit = Path.of(bin);
      if (Files.isExecutable(explicit)) {
        return explicit.toAbsolutePath().toString();
      }
      return bin;
    }
    String[] fallbacks = {
      "/Library/TeX/texbin/" + bin,
      "/opt/homebrew/bin/" + bin,
      "/usr/local/bin/" + bin
    };
    for (String candidate : fallbacks) {
      Path p = Path.of(candidate);
      if (Files.exists(p) && Files.isRegularFile(p)) {
        try {
          if (Files.isExecutable(p)) {
            return p.toAbsolutePath().toString();
          }
        } catch (SecurityException ignored) {
          // fall through
        }
      }
    }
    return bin;
  }

  private void runPdfLatex(String pdflatexBinary, Path workDir, Path texFile)
      throws IOException, InterruptedException {
    ProcessBuilder pb =
        new ProcessBuilder(
            pdflatexBinary,
            "-interaction=nonstopmode",
            "-halt-on-error",
            "-output-directory",
            workDir.toString(),
            texFile.toAbsolutePath().toString());
    pb.directory(workDir.toFile());
    pb.environment().put("PATH", "/Library/TeX/texbin:/usr/bin:/usr/local/bin:/bin");
    pb.redirectErrorStream(true);
    Process process = pb.start();
    String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    int exitCode = process.waitFor();
    if (exitCode != 0) {
      log.error("pdflatex failed (exit {}).\nFull output:\n{}", exitCode, output);
      throw new PdfGenerationException(
          "LaTeX compilation failed. Check server logs for full pdflatex output.");
    }
  }
}
