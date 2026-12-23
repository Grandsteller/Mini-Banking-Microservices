package com.example.transaction_service.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.dto.TransferRequest;
import com.example.transaction_service.event.TransferEvent;
import com.example.transaction_service.exception.IdempotencyConflictException;
import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import com.example.transaction_service.repository.TransferRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

@Service
public class TransferOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(TransferOrchestrator.class);

    private final TransferRepository transferRepo;
    private final AccountGateway accountGateway;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    private final TransferStateService transferStateService;

    public TransferOrchestrator(TransferRepository transferRepository, AccountGateway accountGateway,
                                KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper,TransferStateService transferStateService) {
        this.transferRepo = transferRepository;
        this.accountGateway = accountGateway;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
		this.transferStateService = transferStateService;
    }

    public Transfer transfer(TransferRequest req) {
        if (req.getFromAccount().equals(req.getToAccount())) {
            throw new IllegalArgumentException("fromAccount and toAccount must be different");
        }
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }

        // Idempotency: replay on duplicate key, reject if params differ (Stripe semantics)
        Optional<Transfer> existing = transferRepo.findByIdempotencyKey(req.getIdempotencyKey());
        if (existing.isPresent()) {
            Transfer t = existing.get();
            if (!t.getFromAccountId().equals(req.getFromAccount())
                    || !t.getToAccountId().equals(req.getToAccount())
                    || t.getAmount().compareTo(req.getAmount()) != 0) {
                throw new IdempotencyConflictException(req.getIdempotencyKey());
            }
            return t;
        }

        Transfer t = transferRepo.save(Transfer.pending(req));

        try {
            accountGateway.debit(req.getFromAccount(), req.getIdempotencyKey() + "-DEBIT",
                    createTransactionRequest(req.getAmount(), "-debit"));
            t.setStatus(TransferStatus.DEBITED);
            transferRepo.save(t);
        } catch (CallNotPermittedException e) {
            // Circuit open — call never sent, debit definitely did not happen
            t.setStatus(TransferStatus.FAILED);
            return transferRepo.save(t);
        } catch (FeignException e) {
            if (e.status() == 404 || e.status() == 422) {
            	System.out.println("error :"+e);
                // Definite business failure: debit did not happen
                t.setStatus(TransferStatus.FAILED);
            } else {
            	System.out.println("error :"+e);
                // Timeout, 5xx, or unknown response — debit outcome unknown
                t.setStatus(TransferStatus.UNKNOWN);
            }
            return transferRepo.save(t);
        } catch (Exception e) {
            // Unexpected exception: safest to treat remote outcome as unknown
        	System.out.println("error :"+e);
            
        	t.setStatus(TransferStatus.UNKNOWN);
            return transferRepo.save(t);
        }

        try {
            accountGateway.credit(req.getToAccount(), req.getIdempotencyKey() + "-CREDIT",
                    createTransactionRequest(req.getAmount(), "-credit"));
            return transferStateService.markCompleted(t);
        } catch (CallNotPermittedException e) {
            // Circuit open — call never sent, credit definitely did not happen
            // Debit already succeeded — leave as DEBITED for the recovery job to retry credit
            // when the circuit recovers. Do NOT refund: receiver might still get the money.
            return transferRepo.save(t);
        } catch (FeignException e) {
            if (e.status() == 404 || e.status() == 422) {
                // Definite credit failure — receiver did not receive the money; refund sender
                t.setStatus(TransferStatus.COMPENSATING);
                transferRepo.save(t);
                try {
                    accountGateway.refund(req.getFromAccount(), req.getIdempotencyKey() + "-REFUND",
                            createTransactionRequest(req.getAmount(), "-refund"));
                    t.setStatus(TransferStatus.COMPENSATED);
                } catch (CallNotPermittedException refundEx) {
                    // Circuit open — refund never sent; leave as COMPENSATING for the recovery job
                    t.setStatus(TransferStatus.COMPENSATING);
                } catch (Exception refundEx) {
                    // Genuinely unexpected — flag for manual intervention
                    t.setStatus(TransferStatus.COMPENSATION_FAILED);
                }
            } else {
                // Credit outcome unknown — receiver might already have the money; NEVER refund
                t.setStatus(TransferStatus.UNKNOWN);
            }
        } catch (Exception e) {
            // Unexpected exception: outcome unknown
            t.setStatus(TransferStatus.UNKNOWN);
        }
        
        Transfer result = transferRepo.save(t);
        
       
        return result;
    }

    /**
     * Resume a transfer stuck in DEBITED: retry credit, then compensate if credit
     * fails definitively. Safe to call repeatedly — all downstream keys are idempotent.
     */
   public void resumeFromDebited(Transfer t) {
        try {
            accountGateway.credit(t.getToAccountId(), t.getIdempotencyKey() + "-CREDIT",
                    createTransactionRequest(t.getAmount(), "-credit"));
            transferStateService.markCompleted(t);
        } catch (FeignException e) {
            if (e.status() == 404 || e.status() == 422) {
                // Definite failure — credit will never succeed; fall through to refund
                t.setStatus(TransferStatus.COMPENSATING);
                transferRepo.save(t);
                resumeFromCompensating(t);
            }
            // Still transient — leave as DEBITED so the job retries next cycle
        } catch (Exception e) {
            // Still transient — leave as DEBITED
        }
    }

    /**
     * Resume a transfer stuck in COMPENSATING: retry refund only.
     * Safe to call repeatedly — the refund key is idempotent.
     */
    public void resumeFromCompensating(Transfer t) {
        try {
            accountGateway.refund(t.getFromAccountId(), t.getIdempotencyKey() + "-REFUND",
                    createTransactionRequest(t.getAmount(), "-refund"));
            t.setStatus(TransferStatus.COMPENSATED);
        } catch (FeignException e) {
            if (e.status() == 404 || e.status() == 422) {
                // Refund will never succeed — flag for manual intervention
                t.setStatus(TransferStatus.COMPENSATION_FAILED);
            }
            // Otherwise still transient — leave as COMPENSATING so the job retries next cycle
        } catch (Exception e) {
            // Still transient — leave as COMPENSATING
        }
        transferRepo.save(t);
    }

    private TransactionRequest createTransactionRequest(BigDecimal amount, String desc) {
        return new TransactionRequest(amount, desc);
    }
}
