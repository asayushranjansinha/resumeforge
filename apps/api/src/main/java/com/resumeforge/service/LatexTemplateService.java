package com.resumeforge.service;

import org.springframework.stereotype.Service;

@Service
public class LatexTemplateService {

  public String escapeLatex(String input) {
    if (input == null) {
      return "";
    }
    return input
        .replace("\\", "\\textbackslash{}")
        .replace("&", "\\&")
        .replace("%", "\\%")
        .replace("$", "\\$")
        .replace("#", "\\#")
        .replace("_", "\\_")
        .replace("{", "\\{")
        .replace("}", "\\}")
        .replace("~", "\\textasciitilde{}")
        .replace("^", "\\textasciicircum{}")
        .replace("<", "\\textless{}")
        .replace(">", "\\textgreater{}")
        .replace("\u2013", "--")
        .replace("\u2014", "---")
        .replace("\u2018", "`")
        .replace("\u2019", "'")
        .replace("\u201C", "``")
        .replace("\u201D", "''")
        .replace("\u2022", "\\textbullet{}")
        .replace("\u00A0", " ");
  }
}
