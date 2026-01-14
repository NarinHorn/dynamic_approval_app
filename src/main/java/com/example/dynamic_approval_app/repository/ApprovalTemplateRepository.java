package com.example.dynamic_approval_app.repository;

import com.example.dynamic_approval_app.entity.ApprovalTemplate;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ApprovalTemplateRepository extends ReactiveCrudRepository<ApprovalTemplate, Long> {
    Flux<ApprovalTemplate> findByRequestType(String requestType);
}
