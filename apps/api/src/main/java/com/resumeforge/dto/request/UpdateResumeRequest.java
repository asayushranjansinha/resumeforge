package com.resumeforge.dto.request;

import com.resumeforge.model.GeneratedResume;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateResumeRequest {

  @NotBlank private String resumeId;

  @NotNull private GeneratedResume resume;
}
