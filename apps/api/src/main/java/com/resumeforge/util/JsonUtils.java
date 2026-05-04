package com.resumeforge.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeforge.exception.LlmJsonParseException;
import com.resumeforge.model.Education;
import com.resumeforge.model.GeneratedResume;
import com.resumeforge.model.PersonalProject;
import com.resumeforge.model.ResumeExtraSection;
import com.resumeforge.model.WorkExperience;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JsonUtils {

  private final ObjectMapper objectMapper;

  public String stripMarkdownFence(String raw) {
    String t = raw.trim();
    if (t.startsWith("```")) {
      int start = t.indexOf('\n');
      if (start > 0) {
        t = t.substring(start + 1);
      }
      int end = t.lastIndexOf("```");
      if (end > 0) {
        t = t.substring(0, end).trim();
      }
    }
    return t.trim();
  }

  public GeneratedResume parseResumeJson(String raw) {
    String cleaned = stripMarkdownFence(raw);
    try {
      JsonNode root = objectMapper.readTree(cleaned);
      GeneratedResume r = new GeneratedResume();
      r.setName(text(root, "name"));
      r.setEmail(text(root, "email"));
      r.setPhone(text(root, "phone"));
      r.setLocation(text(root, "location"));
      r.setSummary(text(root, "summary"));

      if (root.has("experience") && root.get("experience").isArray()) {
        List<WorkExperience> list = new ArrayList<>();
        for (JsonNode n : root.get("experience")) {
          WorkExperience w = new WorkExperience();
          w.setCompany(text(n, "company"));
          w.setRole(text(n, "role"));
          w.setStartDate(text(n, "start_date", "startDate"));
          w.setEndDate(text(n, "end_date", "endDate"));
          if (n.has("bullets") && n.get("bullets").isArray()) {
            List<String> bullets = new ArrayList<>();
            n.get("bullets").forEach(b -> bullets.add(b.asText()));
            w.setBullets(bullets);
          }
          list.add(w);
        }
        r.setExperience(list);
      }

      if (root.has("education") && root.get("education").isArray()) {
        List<Education> list = new ArrayList<>();
        for (JsonNode n : root.get("education")) {
          Education e = new Education();
          e.setInstitution(text(n, "institution"));
          e.setDegree(text(n, "degree"));
          e.setField(text(n, "field"));
          e.setGraduationYear(text(n, "graduation_year", "graduationYear"));
          list.add(e);
        }
        r.setEducation(list);
      }

      if (root.has("skills") && root.get("skills").isArray()) {
        List<String> skills = new ArrayList<>();
        root.get("skills").forEach(s -> skills.add(s.asText()));
        r.setSkills(skills);
      }

      if (root.has("certifications") && root.get("certifications").isArray()) {
        List<String> c = new ArrayList<>();
        root.get("certifications").forEach(x -> c.add(x.asText()));
        r.setCertifications(c);
      }

      JsonNode projectsNode = null;
      if (root.has("projects") && root.get("projects").isArray()) {
        projectsNode = root.get("projects");
      } else if (root.has("personal_projects") && root.get("personal_projects").isArray()) {
        projectsNode = root.get("personal_projects");
      }
      if (projectsNode != null) {
        List<PersonalProject> plist = new ArrayList<>();
        for (JsonNode n : projectsNode) {
          PersonalProject p = new PersonalProject();
          p.setName(text(n, "name", "title", "project"));
          p.setRole(text(n, "role"));
          p.setStartDate(text(n, "start_date", "startDate"));
          p.setEndDate(text(n, "end_date", "endDate"));
          p.setUrl(text(n, "url", "link", "repository"));
          if (n.has("technologies") && n.get("technologies").isArray()) {
            List<String> tech = new ArrayList<>();
            n.get("technologies").forEach(t -> tech.add(t.asText()));
            p.setTechnologies(tech);
          }
          if (n.has("bullets") && n.get("bullets").isArray()) {
            List<String> b = new ArrayList<>();
            n.get("bullets").forEach(x -> b.add(x.asText()));
            p.setBullets(b);
          }
          plist.add(p);
        }
        r.setProjects(plist);
      }

      if (root.has("additional_sections") && root.get("additional_sections").isArray()) {
        List<ResumeExtraSection> extras = new ArrayList<>();
        for (JsonNode n : root.get("additional_sections")) {
          ResumeExtraSection s = new ResumeExtraSection();
          s.setTitle(text(n, "title", "heading", "name"));
          if (n.has("items") && n.get("items").isArray()) {
            List<String> items = new ArrayList<>();
            n.get("items").forEach(x -> items.add(x.asText()));
            s.setItems(items);
          } else if (n.has("bullets") && n.get("bullets").isArray()) {
            List<String> items = new ArrayList<>();
            n.get("bullets").forEach(x -> items.add(x.asText()));
            s.setItems(items);
          }
          extras.add(s);
        }
        r.setAdditionalSections(extras);
      }

      return r;
    } catch (Exception e) {
      throw new LlmJsonParseException("Could not parse resume JSON: " + e.getMessage());
    }
  }

  public GeneratedResume parseOrFallback(String raw) {
    try {
      return parseResumeJson(raw);
    } catch (LlmJsonParseException ex) {
      GeneratedResume r = new GeneratedResume();
      r.setRawMarkdown(raw);
      return r;
    }
  }

  private static String text(JsonNode node, String... keys) {
    for (String k : keys) {
      if (node.has(k) && !node.get(k).isNull()) {
        return node.get(k).asText("");
      }
    }
    return "";
  }
}
