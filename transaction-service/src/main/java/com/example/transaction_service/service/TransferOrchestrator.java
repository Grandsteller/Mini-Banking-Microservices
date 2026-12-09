package com.example.transaction_service.service;

import java.math.BigDecimal;
import java.util.concurrent.TimeoutException;

import org.springframework.stereotype.Service;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.dto.TransferRequest;
import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;
import com.example.transaction_service.repository.TransferRepository;

@Service
public class TransferOrchestrator {
	
	private final TransferRepository transferRepo;
	
	private final AccountGateway accountGateway;

	public TransferOrchestrator(TransferRepository transferRepository, AccountGateway accountGateway) {
		this.transferRepo =transferRepository;
		this.accountGateway=accountGateway;
	}

    public Transfer transfer(TransferRequest req) {
        Transfer t = transferRepo.save(Transfer.pending(req));   // step 1, saved first
       
        try {
            accountGateway.debit(req.fromAccount(), req.getIdempotencyKey() + "-DEBIT", createTransactionRequest(req.amount(), "-debit"));
            t.setStatus(TransferStatus.DEBITED);
            transferRepo.save(t);
        } catch (Exception e) {
        	System.out.println(e.getMessage());
            // timeout = outcome unknown, don't guess
            t.setStatus(e instanceof TimeoutException ? TransferStatus.UNKNOWN : TransferStatus.FAILED);
            return transferRepo.save(t);
        }

        try {
            accountGateway.credit(req.toAccount(), req.getIdempotencyKey() +"-CREDIT", createTransactionRequest(req.amount(), "-credit"));
            t.setStatus(TransferStatus.COMPLETED);
        } catch (Exception e) {
        	System.out.println(e.getMessage());
            t.setStatus(TransferStatus.COMPENSATING);
            transferRepo.save(t);
            accountGateway.refund(req.fromAccount(), req.getIdempotencyKey() +"-REFUND", createTransactionRequest(req.amount(), "-refund"));
            t.setStatus(TransferStatus.COMPENSATED);
        }
        return transferRepo.save(t);
    }
    
    private TransactionRequest createTransactionRequest(BigDecimal amount,String desc) {
    	return new TransactionRequest(amount,desc);
    	
    }
}
