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
@Table("approval_action")
public class ApprovalAction {
    @Id
    private Long id;
    private Long requestId;
    private Integer stageOrder;
    private String approverId;
    private String action; // APPROVE, REJECT
    private String comment;
    private LocalDateTime actedAt;
}
