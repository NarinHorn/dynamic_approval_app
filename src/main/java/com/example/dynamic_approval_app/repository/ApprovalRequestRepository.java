package com.example.dynamic_approval_app.repository;

import com.example.dynamic_approval_app.entity.ApprovalRequest;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ApprovalRequestRepository extends ReactiveCrudRepository<ApprovalRequest, Long> {
    Flux<ApprovalRequest> findByRequesterId(String requesterId);
    Flux<ApprovalRequest> findByStatus(String status);
}
