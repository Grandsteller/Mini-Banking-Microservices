package com.example.transaction_service.repository;

import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    List<Transfer> findByStatus(TransferStatus status);
    List<Transfer> findByFromAccountId(Long fromAccountId);
    List<Transfer> findByToAccountId(Long toAccountId);
}
