package com.example.dynamic_approval_app.controller;

import com.example.dynamic_approval_app.dto.*;
import com.example.dynamic_approval_app.entity.*;
import com.example.dynamic_approval_app.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/approval")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    // ===== Template Endpoints =====

    @Operation(summary = "Get all approval templates", description = "Returns all approval templates")
    @GetMapping("/templates")
    public Flux<ApprovalTemplate> getAllTemplates() {
        return approvalService.getAllTemplates();
    }

    @Operation(summary = "Get template detail", description = "Returns a single template by id")
    @GetMapping("/templates/{id}")
    public Mono<ApprovalTemplate> getTemplate(@PathVariable Long id) {
        return approvalService.getTemplate(id);
    }

    @Operation(summary = "Get template stages", description = "Returns ordered approval stages for a template")
    @GetMapping("/templates/{id}/stages")
    public Flux<ApprovalStage> getTemplateStages(@PathVariable Long id) {
        return approvalService.getTemplateStages(id);
    }

    @Operation(summary = "Create approval template", description = "Creates a new template with approver roles")
    @PostMapping("/templates")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApprovalTemplate> createTemplate(@Valid @RequestBody CreateTemplateRequest request) {
        return approvalService.createTemplate(request);
    }

    // ===== Request Endpoints =====

    @Operation(summary = "Submit approval request", description = "Creates a new approval request from a template")
    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApprovalRequest> submitRequest(@Valid @RequestBody CreateApprovalRequest request) {
        return approvalService.submitRequest(request);
    }

    @Operation(summary = "List pending requests", description = "Returns all pending approval requests")
    @GetMapping("/requests/pending")
    public Flux<ApprovalRequest> getPendingRequests() {
        return approvalService.getPendingRequests();
    }

    @Operation(summary = "Requests by requester", description = "Returns requests submitted by a user")
    @GetMapping("/requests/user/{requesterId}")
    public Flux<ApprovalRequest> getRequestsByUser(@PathVariable String requesterId) {
        return approvalService.getRequestsByUser(requesterId);
    }

    @Operation(summary = "Request status", description = "Returns current stage and action history for a request")
    @GetMapping("/requests/{id}/status")
    public Mono<ApprovalStatusResponse> getRequestStatus(@PathVariable Long id) {
        return approvalService.getRequestStatus(id);
    }

    // ===== Approval Action =====

    @Operation(summary = "Approve or reject request", description = "Processes an approval decision for current stage")
    @PostMapping("/requests/{id}/action")
    public Mono<ApprovalRequest> processApproval(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalActionRequest request) {
        return approvalService.processApproval(id, request);
    }
}
