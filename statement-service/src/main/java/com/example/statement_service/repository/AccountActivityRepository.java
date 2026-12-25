package com.example.statement_service.repository;

import com.example.statement_service.entity.AccountActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountActivityRepository extends JpaRepository<AccountActivity, Long> {
    List<AccountActivity> findTop20ByAccountIdOrderByOccurredAtDesc(Long accountId);
}
