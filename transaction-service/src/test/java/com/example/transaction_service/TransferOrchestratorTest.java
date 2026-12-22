package com.example.transaction_service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import feign.FeignException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.kafka.core.KafkaTemplate;

import com.example.transaction_service.dto.TransferRequest;
import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import com.example.transaction_service.repository.TransferRepository;
import com.example.transaction_service.service.AccountGateway;
import com.example.transaction_service.service.TransferOrchestrator;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class TransferOrchestratorTest {

    @Mock TransferRepository transferRepo;
    @Mock AccountGateway accountGateway;
    @Mock KafkaTemplate<String, String> kafkaTemplate;
    @Mock ObjectMapper objectMapper;
    @InjectMocks TransferOrchestrator orchestrator;

    // Returns the same Transfer object that was passed to save() so mutations are visible.
    private void stubRepo() {
        when(transferRepo.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void happyPath_setsStatusCompleted() {
        stubRepo();
        TransferRequest req = new TransferRequest(1L, 2L, new BigDecimal("100.00"));
        req.setIdempotencyKey("txn-happy-001");

        Transfer result = orchestrator.transfer(req);

        assertThat(result.getStatus()).isEqualTo(TransferStatus.COMPLETED);
        verify(accountGateway).debit(eq(1L), contains("DEBIT"), any());
        verify(accountGateway).credit(eq(2L), contains("CREDIT"), any());
        verify(accountGateway, never()).refund(any(), any(), any());
    }

    @Test
    void whenCreditFails_refundIsCalledAndStatusIsCompensated() {
        stubRepo();
        TransferRequest req = new TransferRequest(1L, 9999L, new BigDecimal("50.00"));
        req.setIdempotencyKey("txn-fail-001");

        // Simulate what account-service returns for an unknown account: HTTP 404
        FeignException notFound = mock(FeignException.class);
        when(notFound.status()).thenReturn(404);
        doThrow(notFound).when(accountGateway).credit(eq(9999L), any(), any());

        Transfer result = orchestrator.transfer(req);

        assertThat(result.getStatus()).isEqualTo(TransferStatus.COMPENSATED);
        verify(accountGateway).debit(eq(1L), any(), any());
        verify(accountGateway).refund(eq(1L), contains("REFUND"), any());
    }
}
