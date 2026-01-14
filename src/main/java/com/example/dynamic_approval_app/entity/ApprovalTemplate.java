package com.example.dynamic_approval_app.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("approval_template")
public class ApprovalTemplate {
    @Id
    private Long id;
    private String name;
    private String requestType;
    private Integer totalStages;
    private LocalDateTime createdAt;
}
