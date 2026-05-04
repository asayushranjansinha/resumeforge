package com.resumeforge.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class PersonalProject {
  private String name = "";
  /** e.g. Creator, Maintainer, Contributor */
  private String role = "";
  private String startDate = "";
  private String endDate = "";
  private String url = "";
  private List<String> technologies = new ArrayList<>();
  private List<String> bullets = new ArrayList<>();
}
