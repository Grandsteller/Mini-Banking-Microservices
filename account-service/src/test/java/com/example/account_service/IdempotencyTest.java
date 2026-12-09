package com.example.account_service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.account_service.dto.TransactionRequest;
import com.example.account_service.entity.Account;
import com.example.account_service.repository.AccountRepository;
import com.example.account_service.service.AccountTransactionService;

/**
 * Verifies that sending the same idempotency key twice does NOT debit the
 * account a second time. Uses H2 (auto-configured by @DataJpaTest).
 */
@DataJpaTest
@Import(AccountTransactionService.class)
class IdempotencyTest {

    @Autowired AccountTransactionService service;
    @Autowired AccountRepository accountRepo;

    /**
     * NOT_SUPPORTED suspends the outer test-managed transaction so that each
     * service call runs in its own transaction with the declared isolation level
     * (REPEATABLE_READ). Without this, H2 would reject the mid-transaction
     * isolation-level change.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void duplicateDebitKeyDoesNotDebitTwice() {
        // Arrange
        Account acc = new Account();
        acc.setAccountNumber("ACC-IDEM-001");
        acc.setBalance(new BigDecimal("1000.00"));
        acc.setOwnerId("alice");
        acc = accountRepo.save(acc);

        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("100.00"));
        req.setDescription("test-debit");

        // Act – send the same idempotency key twice
        service.debit(acc.getId(), "idem-key-123", req);
        service.debit(acc.getId(), "idem-key-123", req);

        // Assert – balance debited only once (1000 - 100 = 900)
        Account updated = accountRepo.findById(acc.getId()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo("900.00");
    }
}
