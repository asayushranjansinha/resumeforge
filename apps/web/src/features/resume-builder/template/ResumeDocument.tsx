import type { GeneratedResume } from "../types";
import "./resume-document.css";

type Props = { resume: GeneratedResume };

function ResumeSubheading({
  line1Left,
  line1Right,
  line2Left,
  line2Right,
}: {
  line1Left: string;
  line1Right: string;
  line2Left: string;
  line2Right: string;
}) {
  return (
    <div className="resume-subheading">
      <div className="resume-subheading-row resume-subheading-row--primary">
        <span className="resume-sub-left">{line1Left}</span>
        <span className="resume-sub-right">{line1Right}</span>
      </div>
      {(line2Left || line2Right) && (
        <div className="resume-subheading-row resume-subheading-row--secondary">
          <span className="resume-sub-left">{line2Left}</span>
          <span className="resume-sub-right">{line2Right}</span>
        </div>
      )}
    </div>
  );
}

export function ResumeDocument({ resume }: Props) {
  const hasHeader =
    resume.name?.trim() ||
    resume.email?.trim() ||
    resume.phone?.trim() ||
    resume.location?.trim();

  return (
    <article className="resume-document">
      {hasHeader ? (
        <header className="resume-header">
          <div className="resume-header-row">
            {resume.name?.trim() ? (
              <div className="resume-header-name">{resume.name}</div>
            ) : (
              <div className="resume-header-left" />
            )}
            {resume.email?.trim() ? (
              <div className="resume-header-right">
                <span className="resume-header-label">Email: </span>
                <a href={`mailto:${resume.email}`}>{resume.email}</a>
              </div>
            ) : null}
          </div>
          <div className="resume-header-row">
            <div className="resume-header-left">
              {resume.location?.trim() ? resume.location : "\u00a0"}
            </div>
            {resume.phone?.trim() ? (
              <div className="resume-header-right">
                <span className="resume-header-label">Mobile: </span>
                {resume.phone}
              </div>
            ) : (
              <div className="resume-header-right" />
            )}
          </div>
        </header>
      ) : null}

      {resume.summary?.trim() ? (
        <section>
          <h2>Summary</h2>
          <p className="resume-summary">{resume.summary}</p>
        </section>
      ) : null}

      {(resume.experience ?? []).length > 0 ? (
        <section>
          <h2>Experience</h2>
          {(resume.experience ?? []).map((exp, i) => {
            const dates = [exp.start_date, exp.end_date].filter(Boolean).join(" – ");
            return (
              <div key={i}>
                <ResumeSubheading
                  line1Left={exp.company || ""}
                  line1Right=""
                  line2Left={exp.role || ""}
                  line2Right={dates}
                />
                {(exp.bullets ?? []).length > 0 ? (
                  <ul className="resume-list-tight">
                    {exp.bullets.map((b, j) => (
                      <li key={j}>{b}</li>
                    ))}
                  </ul>
                ) : null}
              </div>
            );
          })}
        </section>
      ) : null}

      {(resume.projects ?? []).length > 0 ? (
        <section>
          <h2>Projects</h2>
          <ul className="resume-list-tight">
            {(resume.projects ?? []).map((p, i) => {
              const dates = [p.start_date, p.end_date].filter(Boolean).join(" – ");
              const parenParts = [
                p.role,
                p.technologies?.length ? p.technologies.join(", ") : "",
                dates,
              ].filter(Boolean);
              const title =
                parenParts.length > 0
                  ? `${p.name} (${parenParts.join(", ")})`
                  : p.name;
              const body = [
                ...(p.bullets ?? []).filter(Boolean),
                p.url?.trim(),
              ]
                .filter(Boolean)
                .join(" ");
              return (
                <li key={i} className="resume-project-item">
                  <strong>{title}</strong>
                  {body ? `: ${body}` : ""}
                </li>
              );
            })}
          </ul>
        </section>
      ) : null}

      {(resume.education ?? []).length > 0 ? (
        <section>
          <h2>Education</h2>
          {(resume.education ?? []).map((ed, i) => {
            const degreeField = [ed.degree, ed.field].filter(Boolean).join(", ");
            return (
              <ResumeSubheading
                key={i}
                line1Left={ed.institution || ""}
                line1Right=""
                line2Left={degreeField}
                line2Right={ed.graduation_year || ""}
              />
            );
          })}
        </section>
      ) : null}

      {(resume.certifications ?? []).length > 0 ? (
        <section>
          <h2>Certifications</h2>
          <ul className="resume-list-tight">
            {(resume.certifications ?? []).map((c, j) => (
              <li key={j}>{c}</li>
            ))}
          </ul>
        </section>
      ) : null}

      {(resume.skills ?? []).length > 0 ? (
        <section>
          <h2>Skills Summary</h2>
          <p className="resume-skill-line">
            <strong>Skills</strong>
            {": "}
            {(resume.skills ?? []).join(", ")}
          </p>
        </section>
      ) : null}

      {(resume.additional_sections ?? []).map((sec, i) =>
        sec.title?.trim() && (sec.items ?? []).length > 0 ? (
          <section key={i}>
            <h2>{sec.title}</h2>
            <ul className="resume-list-tight">
              {(sec.items ?? []).map((item, j) => (
                <li key={j}>{item}</li>
              ))}
            </ul>
          </section>
        ) : null
      )}
    </article>
  );
}
