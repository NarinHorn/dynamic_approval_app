package com.example.dynamic_approval_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateApprovalRequest {
    @NotNull
    private Long templateId;
    @NotBlank
    private String requesterId;
    @NotBlank
    private String title;
}
