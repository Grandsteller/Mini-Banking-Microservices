package com.example.statement_service.service;

import com.example.statement_service.dto.AccountOpenedEvent;
import com.example.statement_service.dto.TransferCompletedEvent;
import com.example.statement_service.entity.AccountActivity;
import com.example.statement_service.entity.AccountSummary;
import com.example.statement_service.entity.ProcessedEvent;
import com.example.statement_service.repository.AccountActivityRepository;
import com.example.statement_service.repository.AccountSummaryRepository;
import com.example.statement_service.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatementProjectionService {

    private static final Logger log = LoggerFactory.getLogger(StatementProjectionService.class);

    private final AccountSummaryRepository summaryRepo;
    private final AccountActivityRepository activityRepo;
    private final ProcessedEventRepository processedRepo;

    public StatementProjectionService(AccountSummaryRepository summaryRepo,
                                      AccountActivityRepository activityRepo,
                                      ProcessedEventRepository processedRepo) {
        this.summaryRepo = summaryRepo;
        this.activityRepo = activityRepo;
        this.processedRepo = processedRepo;
    }

    /**
     * AccountOpened → upsert account_summary with accountNumber and ownerUsername.
     * If a placeholder already exists (TransferCompleted arrived first), fill in the missing fields.
     */
    @Transactional
    public void handleAccountOpened(String eventId, AccountOpenedEvent event) {
        if (processedRepo.existsByEventId(eventId)) {
            log.info("Duplicate AccountOpened event {} skipped", eventId);
            return;
        }
        processedRepo.save(new ProcessedEvent(eventId));

        AccountSummary summary = summaryRepo.findById(event.accountId())
                .orElse(AccountSummary.placeholder(event.accountId()));

        summary.setAccountNumber(event.accountNumber());
        summary.setOwnerUsername(event.ownerUsername());
        summaryRepo.save(summary);

        log.info("AccountSummary upserted for accountId={}", event.accountId());
    }

    /**
     * TransferCompleted → insert SENT row for sender, RECEIVED row for receiver,
     * update both summaries' totals.
     * The UNIQUE (transfer_id, direction) constraint is a second idempotency guard against races.
     */
    @Transactional
    public void handleTransferCompleted(String eventId, TransferCompletedEvent event) {
        if (processedRepo.existsByEventId(eventId)) {
            log.info("Duplicate TransferCompleted event {} skipped", eventId);
            return;
        }
        processedRepo.save(new ProcessedEvent(eventId));

        // ── Sender side ───────────────────────────────────────────────────────
        activityRepo.save(AccountActivity.sent(event));

        AccountSummary senderSummary = summaryRepo.findById(event.fromAccountId())
                .orElse(AccountSummary.placeholder(event.fromAccountId()));
        senderSummary.addSent(event.amount());
        summaryRepo.save(senderSummary);

        // ── Receiver side ─────────────────────────────────────────────────────
        activityRepo.save(AccountActivity.received(event));

        AccountSummary receiverSummary = summaryRepo.findById(event.toAccountId())
                .orElse(AccountSummary.placeholder(event.toAccountId()));
        receiverSummary.addReceived(event.amount());
        summaryRepo.save(receiverSummary);

        log.info("TransferCompleted projected: transferId={} from={} to={}",
                event.transferId(), event.fromAccountId(), event.toAccountId());
    }
}
