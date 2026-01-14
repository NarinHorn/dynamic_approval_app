package com.example.dynamic_approval_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ApprovalActionRequest {
    @NotBlank
    private String approverId;
    @NotBlank
    @Pattern(regexp = "APPROVE|REJECT")
    private String action;
    private String comment;
}
