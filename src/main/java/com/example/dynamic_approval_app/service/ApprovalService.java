package com.example.dynamic_approval_app.service;

import com.example.dynamic_approval_app.dto.*;
import com.example.dynamic_approval_app.entity.*;
import com.example.dynamic_approval_app.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalTemplateRepository templateRepository;
    private final ApprovalStageRepository stageRepository;
    private final ApprovalRequestRepository requestRepository;
    private final ApprovalActionRepository actionRepository;

    // ===== Template Management =====

    public Flux<ApprovalTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }

    public Mono<ApprovalTemplate> getTemplate(Long id) {
        return templateRepository.findById(id);
    }

    @Transactional
    public Mono<ApprovalTemplate> createTemplate(CreateTemplateRequest request) {
        ApprovalTemplate template = ApprovalTemplate.builder()
                .name(request.getName())
                .requestType(request.getRequestType())
                .totalStages(request.getApproverRoles().size())
                .createdAt(LocalDateTime.now())
                .build();

        return templateRepository.save(template)
                .flatMap(savedTemplate -> {
                    // Create stages for this template base on the approver roles size
                    return Flux.fromIterable(request.getApproverRoles())
                            .index()
                            .flatMap(tuple -> {
                                ApprovalStage stage = ApprovalStage.builder()
                                        .templateId(savedTemplate.getId())
                                        .stageOrder(tuple.getT1().intValue() + 1)
                                        .approverRole(tuple.getT2())
                                        .build();
                                return stageRepository.save(stage);
                            })
                            .then(Mono.just(savedTemplate));
                });
    }

    public Flux<ApprovalStage> getTemplateStages(Long templateId) {
        return stageRepository.findByTemplateIdOrderByStageOrder(templateId);
    }

    // ===== Request Submission =====

    @Transactional
    public Mono<ApprovalRequest> submitRequest(CreateApprovalRequest request) {
        return templateRepository.findById(request.getTemplateId())
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Template not found")))
                .flatMap(template -> {
                    ApprovalRequest approvalRequest = ApprovalRequest.builder()
                            .templateId(template.getId())
                            .requesterId(request.getRequesterId())
                            .title(request.getTitle())
                            .currentStage(1)
                            .status("PENDING")
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    return requestRepository.save(approvalRequest);
                })
                .doOnSuccess(req -> log.info("Request submitted: id={}, title={}", req.getId(), req.getTitle()));
    }

    public Flux<ApprovalRequest> getRequestsByUser(String requesterId) {
        return requestRepository.findByRequesterId(requesterId);
    }

    public Flux<ApprovalRequest> getPendingRequests() {
        return requestRepository.findByStatus("PENDING");
    }

    // ===== Approval Flow =====

    @Transactional
    public Mono<ApprovalRequest> processApproval(Long requestId, ApprovalActionRequest actionRequest) {
        return requestRepository.findById(requestId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Request not found")))
                .filter(req -> "PENDING".equals(req.getStatus()))
                .switchIfEmpty(Mono.error(new IllegalStateException("Request is not pending")))
                .flatMap(request -> templateRepository.findById(request.getTemplateId())
                        .flatMap(template -> {
                            // Record the action
                            ApprovalAction action = ApprovalAction.builder()
                                    .requestId(requestId)
                                    .stageOrder(request.getCurrentStage())
                                    .approverId(actionRequest.getApproverId())
                                    .action(actionRequest.getAction())
                                    .comment(actionRequest.getComment())
                                    .actedAt(LocalDateTime.now())
                                    .build();

                            return actionRepository.save(action)
                                    .then(Mono.defer(() -> {
                                        if ("REJECT".equals(actionRequest.getAction())) {
                                            // Rejected -> final state
                                            request.setStatus("REJECTED");
                                            request.setUpdatedAt(LocalDateTime.now());
                                            log.info("Request {} REJECTED at stage {}", requestId, request.getCurrentStage());
                                        } else if (request.getCurrentStage() >= template.getTotalStages()) {
                                            // Last stage approved -> fully approved
                                            request.setStatus("APPROVED");
                                            request.setUpdatedAt(LocalDateTime.now());
                                            log.info("Request {} fully APPROVED", requestId);
                                        } else {
                                            // Move to next stage
                                            request.setCurrentStage(request.getCurrentStage() + 1);
                                            request.setUpdatedAt(LocalDateTime.now());
                                            log.info("Request {} moved to stage {}", requestId, request.getCurrentStage());
                                        }
                                        return requestRepository.save(request);
                                    }));
                        }));
    }

    // ===== Status Check =====

    public Mono<ApprovalStatusResponse> getRequestStatus(Long requestId) {
        return requestRepository.findById(requestId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Request not found")))
                .flatMap(request -> {
                    Mono<ApprovalStage> currentStageMono = stageRepository
                            .findByTemplateIdAndStageOrder(request.getTemplateId(), request.getCurrentStage());
                    Mono<ApprovalTemplate> templateMono = templateRepository.findById(request.getTemplateId());
                    Flux<ApprovalAction> actionsFlux = actionRepository.findByRequestIdOrderByActedAt(requestId);

                    return Mono.zip(currentStageMono, templateMono, actionsFlux.collectList())
                            .map(tuple -> ApprovalStatusResponse.builder()
                                    .request(request)
                                    .currentStageInfo(tuple.getT1())
                                    .totalStages(tuple.getT2().getTotalStages())
                                    .actionHistory(tuple.getT3())
                                    .build());
                });
    }
}
