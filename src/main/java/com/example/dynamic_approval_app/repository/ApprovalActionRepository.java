package com.example.dynamic_approval_app.repository;

import com.example.dynamic_approval_app.entity.ApprovalAction;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ApprovalActionRepository extends ReactiveCrudRepository<ApprovalAction, Long> {
    Flux<ApprovalAction> findByRequestIdOrderByActedAt(Long requestId);
}
