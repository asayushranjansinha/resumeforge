package com.resumeforge.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/** User-defined titled blocks: Awards, Publications, Volunteer work, Languages, etc. */
@Data
public class ResumeExtraSection {
  private String title = "";
  private List<String> items = new ArrayList<>();
}
