package com.example.dynamic_approval_app.dto;

import com.example.dynamic_approval_app.entity.ApprovalAction;
import com.example.dynamic_approval_app.entity.ApprovalRequest;
import com.example.dynamic_approval_app.entity.ApprovalStage;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ApprovalStatusResponse {
    private ApprovalRequest request;
    private ApprovalStage currentStageInfo;
    private Integer totalStages;
    private List<ApprovalAction> actionHistory;
}
