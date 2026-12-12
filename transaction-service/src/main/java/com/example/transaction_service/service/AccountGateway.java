package com.example.transaction_service.service;

import javax.naming.ServiceUnavailableException;

import org.springframework.stereotype.Service;

import com.example.transaction_service.client.AccountClient;
import com.example.transaction_service.dto.AccountResponse;
import com.example.transaction_service.dto.TransactionRequest;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
public class AccountGateway {

    private final AccountClient accountClient;

    public AccountGateway(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    @Retry(name = "accountService")
    @CircuitBreaker(name = "accountService", fallbackMethod = "accountFallback")
    public AccountResponse getAccount(Long id) {
        return accountClient.getAccount(id);
    }

    private AccountResponse accountFallback(Long id, Throwable ex) throws ServiceUnavailableException {
        throw new ServiceUnavailableException("Account service is temporarily unavailable");
    }

    // Safe to retry because debit uses an idempotency key — a repeated call
    // after a transient failure returns the cached result, not a double debit.
    // No fallbackMethod: the real exception (FeignException 404/422, CallNotPermittedException,
    // etc.) must reach the orchestrator unchanged so it can apply the correct saga state.
    @Retry(name = "accountService")
    @CircuitBreaker(name = "accountService")
    public void debit(Long id, String idempotencyKey, TransactionRequest request) {
        accountClient.debit(id, idempotencyKey, request);
    }

    @Retry(name = "accountService")
    @CircuitBreaker(name = "accountService")
    public void credit(Long id, String idempotencyKey, TransactionRequest request) {
        accountClient.credit(id, idempotencyKey, request);
    }

    @Retry(name = "accountService")
    @CircuitBreaker(name = "accountService")
    public void refund(Long id, String idempotencyKey, TransactionRequest request) {
        accountClient.refund(id, idempotencyKey, request);
    }
}