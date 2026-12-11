package com.example.transaction_service.job;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import com.example.transaction_service.repository.TransferRepository;
import com.example.transaction_service.service.TransferOrchestrator;

@Component
public class TransferRecoveryJob {

    private static final Logger log = LoggerFactory.getLogger(TransferRecoveryJob.class);

    private final TransferRepository transferRepo;
    private final TransferOrchestrator orchestrator;

    @Value("${recovery.job.stuck-after-minutes:2}")
    private int stuckAfterMinutes;

    public TransferRecoveryJob(TransferRepository transferRepo, TransferOrchestrator orchestrator) {
        this.transferRepo = transferRepo;
        this.orchestrator = orchestrator;
    }

    @Scheduled(fixedDelayString = "${recovery.job.fixed-delay-ms:60000}")
    public void recoverStuckTransfers() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(stuckAfterMinutes);

        List<Transfer> stuck = transferRepo.findByStatusInAndUpdatedAtBefore(
                List.of(TransferStatus.DEBITED, TransferStatus.COMPENSATING, TransferStatus.UNKNOWN),
                cutoff);

        if (stuck.isEmpty()) {
            return;
        }

        log.info("Recovery job found {} stuck transfer(s) older than {} minutes", stuck.size(), stuckAfterMinutes);

        for (Transfer t : stuck) {
            try {
                switch (t.getStatus()) {
                    case DEBITED -> {
                        log.info("Retrying credit step for transfer {} (key={})", t.getId(), t.getIdempotencyKey());
                        orchestrator.resumeFromDebited(t);
                        log.info("Transfer {} now has status {}", t.getId(), t.getStatus());
                    }
                    case COMPENSATING -> {
                        log.info("Retrying refund step for transfer {} (key={})", t.getId(), t.getIdempotencyKey());
                        orchestrator.resumeFromCompensating(t);
                        log.info("Transfer {} now has status {}", t.getId(), t.getStatus());
                    }
                    case UNKNOWN -> {
                        // Outcome is genuinely ambiguous — cannot safely retry either direction.
                        // Log for manual review / ops alert; do not touch money.
                        log.warn("Transfer {} (key={}) is UNKNOWN since {}. Manual reconciliation required.",
                                t.getId(), t.getIdempotencyKey(), t.getUpdatedAt());
                    }
                    default -> { /* nothing to do */ }
                }
            } catch (Exception e) {
                log.error("Recovery attempt failed for transfer {} — will retry next cycle", t.getId(), e);
            }
        }
    }
}
