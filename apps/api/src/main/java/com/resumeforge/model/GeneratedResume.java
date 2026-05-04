package com.resumeforge.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class GeneratedResume {
  private String name = "";
  private String email = "";
  private String phone = "";
  private String location = "";
  private String summary = "";
  private List<WorkExperience> experience = new ArrayList<>();
  private List<Education> education = new ArrayList<>();
  private List<String> skills = new ArrayList<>();
  private List<String> certifications = new ArrayList<>();
  /** Personal / side projects from the source resume — must be preserved when present. */
  private List<PersonalProject> projects = new ArrayList<>();
  /** Other titled sections (awards, publications, volunteer, languages, etc.). */
  private List<ResumeExtraSection> additionalSections = new ArrayList<>();
  private String rawMarkdown;
}
