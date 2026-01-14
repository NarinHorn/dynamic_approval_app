package com.example.dynamic_approval_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateTemplateRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String requestType;
    @NotEmpty
    private List<String> approverRoles; // ordered list of roles
}
