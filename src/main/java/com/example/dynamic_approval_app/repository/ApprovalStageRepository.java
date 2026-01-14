package com.example.dynamic_approval_app.repository;

import com.example.dynamic_approval_app.entity.ApprovalStage;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ApprovalStageRepository extends ReactiveCrudRepository<ApprovalStage, Long> {
    Flux<ApprovalStage> findByTemplateIdOrderByStageOrder(Long templateId);
    Mono<ApprovalStage> findByTemplateIdAndStageOrder(Long templateId, Integer stageOrder);
}
