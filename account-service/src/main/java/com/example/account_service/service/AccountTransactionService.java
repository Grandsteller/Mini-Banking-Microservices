package com.example.account_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.example.account_service.dto.AccountResponse;
import com.example.account_service.dto.TransactionRequest;
import com.example.account_service.dto.TransactionResponse;
import com.example.account_service.entity.Account;
import com.example.account_service.entity.IdempotencyKey;
import com.example.account_service.exception.AccountNotFoundException;
import com.example.account_service.exception.InsufficientFundsException;
import com.example.account_service.repository.AccountRepository;
import com.example.account_service.repository.IdempotencyKeyRepository;

@Service
public class AccountTransactionService {

    private final AccountRepository accountRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public AccountTransactionService(AccountRepository accountRepository,
                                     IdempotencyKeyRepository idempotencyKeyRepository) {
        this.accountRepository = accountRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
    }

    public AccountResponse getAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        return new AccountResponse(account.getId(), account.getAccountNumber(), account.getBalance(), account.getOwnerId());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public TransactionResponse debit(Long accountId, String idempotencyKeyValue,
                                     TransactionRequest request) {
        Optional<IdempotencyKey> existing = idempotencyKeyRepository.findByKey(idempotencyKeyValue);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException();
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        return saveIdempotencyKey(idempotencyKeyValue, accountId, "DEBIT",
                request.getAmount(), account.getBalance());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public TransactionResponse credit(Long accountId, String idempotencyKeyValue,
                                      TransactionRequest request) {
        Optional<IdempotencyKey> existing = idempotencyKeyRepository.findByKey(idempotencyKeyValue);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        return saveIdempotencyKey(idempotencyKeyValue, accountId, "CREDIT",
                request.getAmount(), account.getBalance());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public TransactionResponse refund(Long accountId, String idempotencyKeyValue,
                                      TransactionRequest request) {
        Optional<IdempotencyKey> existing = idempotencyKeyRepository.findByKey(idempotencyKeyValue);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        return saveIdempotencyKey(idempotencyKeyValue, accountId, "REFUND",
                request.getAmount(), account.getBalance());
    }

    private TransactionResponse saveIdempotencyKey(String keyValue, Long accountId,
                                                   String operation, BigDecimal amount,
                                                   BigDecimal resultBalance) {
        IdempotencyKey record = new IdempotencyKey();
        record.setKey(keyValue);
        record.setAccountId(accountId);
        record.setOperation(operation);
        record.setAmount(amount);
        record.setResultBalance(resultBalance);
        record.setCreatedAt(LocalDateTime.now());
        idempotencyKeyRepository.save(record);

        return new TransactionResponse(accountId, resultBalance, operation, amount, keyValue);
    }

    private TransactionResponse toResponse(IdempotencyKey record) {
        return new TransactionResponse(
                record.getAccountId(),
                record.getResultBalance(),
                record.getOperation(),
                record.getAmount(),
                record.getKey()
        );
    }
}
