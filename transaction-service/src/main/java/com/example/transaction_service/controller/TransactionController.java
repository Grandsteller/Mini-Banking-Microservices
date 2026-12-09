package com.example.transaction_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.transaction_service.dto.AccountResponse;
import com.example.transaction_service.dto.TransferRequest;
import com.example.transaction_service.dto.TransferResponse;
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
    @GetMapping("/api/accounts/{id}")
    public String getAccountResult() {
        AccountResponse res = accountGateway.getAccount(1L);
        return "Account NO : " + res.getAccountNO();
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequest req) {
        Transfer result = transferOrchestrator.transfer(req);
        return ResponseEntity.ok(TransferResponse.from(result));
    }
}
