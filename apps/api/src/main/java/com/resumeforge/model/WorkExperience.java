package com.resumeforge.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class WorkExperience {
  private String company;
  private String role;
  private String startDate;
  private String endDate;
  private List<String> bullets = new ArrayList<>();
}
