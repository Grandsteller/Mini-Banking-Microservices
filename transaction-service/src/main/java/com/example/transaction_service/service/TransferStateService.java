package com.example.transaction_service.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.transaction_service.dto.TransferCompletedEvent;
import com.example.transaction_service.model.OutboxEvent;
import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import com.example.transaction_service.repository.OutboxEventRepository;
import com.example.transaction_service.repository.TransferRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

@Service
public class TransferStateService {

    private final TransferRepository transferRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;

    // constructor
	public TransferStateService(TransferRepository transferRepo, OutboxEventRepository outboxRepo,
			ObjectMapper objectMapper) {

		this.transferRepo = transferRepo;
		this.outboxRepo = outboxRepo;
		this.objectMapper = objectMapper;
	}
    
    @Transactional
    public Transfer markCompleted(Transfer t) {
        t.setStatus(TransferStatus.COMPLETED);
        Transfer saved = transferRepo.save(t);

        
        TransferCompletedEvent event =
        	    new TransferCompletedEvent(
        	        UUID.randomUUID().toString(),
        	        saved.getId(),
        	        saved.getFromAccountId(),
        	        saved.getToAccountId(),
        	        saved.getAmount(),
        	        saved.getStatus().name()
        	    );

        	outboxRepo.save(OutboxEvent.of(
        	    "TransferCompleted",
        	    String.valueOf(saved.getId()),
        	    String.valueOf(saved.getFromAccountId()),
        	    toJson(event)
        	));
        return saved;
    }
    
    private String toJson(TransferCompletedEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize transfer event", e);
        }
    }
}
