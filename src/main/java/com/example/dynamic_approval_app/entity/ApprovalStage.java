package com.example.dynamic_approval_app.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("approval_stage")
public class ApprovalStage {
    @Id
    private Long id;
    private Long templateId;
    private Integer stageOrder;
    private String approverRole;
}
