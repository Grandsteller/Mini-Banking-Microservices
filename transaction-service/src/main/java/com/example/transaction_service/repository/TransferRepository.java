package com.example.transaction_service.repository;

import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);
    List<Transfer> findByStatusInAndUpdatedAtBefore(List<TransferStatus> statuses, LocalDateTime cutoff);
    List<Transfer> findByStatus(TransferStatus status);
    List<Transfer> findByFromAccountId(Long fromAccountId);
    List<Transfer> findByToAccountId(Long toAccountId);
}
