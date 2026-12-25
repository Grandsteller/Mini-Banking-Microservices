package com.example.statement_service.repository;

import com.example.statement_service.entity.AccountSummary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountSummaryRepository extends JpaRepository<AccountSummary, Long> {}
