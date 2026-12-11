package com.example.transaction_service.controller;

import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.transaction_service.dto.AccountResponse;
import com.example.transaction_service.dto.TransferRequest;
import com.example.transaction_service.dto.TransferResponse;
import com.example.transaction_service.exception.IdempotencyConflictException;
import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.service.AccountGateway;
import com.example.transaction_service.service.TransferOrchestrator;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final AccountGateway accountGateway;
    private final TransferOrchestrator transferOrchestrator;

    public TransactionController(AccountGateway accountGateway, TransferOrchestrator transferOrchestrator) {
        this.accountGateway = accountGateway;
        this.transferOrchestrator = transferOrchestrator;
    }

    @PreAuthorize("@accountSecurity.isOwner(#id, authentication)")
    @GetMapping("/accounts/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountGateway.getAccount(id));
    }

    @PreAuthorize("@accountSecurity.isOwner(#req.fromAccount, authentication)")
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest req) {
        Transfer result = transferOrchestrator.transfer(req);
        return ResponseEntity.ok(TransferResponse.from(result));
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<Map<String, String>> handleIdempotencyConflict(IdempotencyConflictException e) {
        return ResponseEntity.unprocessableEntity().body(Map.of("error", e.getMessage()));
    }
}
