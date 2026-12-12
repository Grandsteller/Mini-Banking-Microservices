package com.example.account_service.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.account_service.dto.AccountResponse;
import com.example.account_service.dto.TransactionRequest;
import com.example.account_service.dto.TransactionResponse;
import com.example.account_service.exception.AccountNotFoundException;
import com.example.account_service.exception.InsufficientFundsException;
import com.example.account_service.service.AccountTransactionService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountTransactionService transactionService;

    public AccountController(AccountTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PreAuthorize("hasAuthority('SCOPE_internal') or @accountSecurity.isOwner(#id, authentication)")
    @GetMapping("/{id}")
    public ResponseEntity<?> getAccount(@PathVariable Long id) {
        try {
            AccountResponse response = transactionService.getAccount(id);
            return ResponseEntity.ok(response);
        } catch (AccountNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping("/{id}/debit")
    public ResponseEntity<?> debit(
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody TransactionRequest request) {
        try {
            TransactionResponse response = transactionService.debit(id, idempotencyKey, request);
            return ResponseEntity.ok(response);
        } catch (AccountNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (InsufficientFundsException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping("/{id}/credit")
    public ResponseEntity<?> credit(
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody TransactionRequest request) {
        try {
            TransactionResponse response = transactionService.credit(id, idempotencyKey, request);
            return ResponseEntity.ok(response);
        } catch (AccountNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('SCOPE_internal')")
    @PostMapping("/{id}/refund")
    public ResponseEntity<?> refund(
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody TransactionRequest request) {
        try {
            TransactionResponse response = transactionService.refund(id, idempotencyKey, request);
            return ResponseEntity.ok(response);
        } catch (AccountNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
