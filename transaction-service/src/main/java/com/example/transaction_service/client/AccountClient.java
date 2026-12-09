package com.example.transaction_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.example.transaction_service.dto.AccountResponse;
import com.example.transaction_service.dto.TransactionRequest;

@FeignClient(
		  name = "account-service",
		  url = "${account.service.url:http://account-service:8083}"
		    )
			public interface AccountClient {
				@GetMapping("/api/accounts/{id}")
				AccountResponse getAccount(@PathVariable("id") Long id);

				@PostMapping("/api/accounts/{id}/debit")
				public ResponseEntity<?> debit(@PathVariable("id") Long id,
						@RequestHeader("Idempotency-Key") String idempotencyKey,
						@RequestBody TransactionRequest request);

				@PostMapping("/api/accounts/{id}/credit")
				public ResponseEntity<?> credit(@PathVariable("id") Long id,
						@RequestHeader("Idempotency-Key") String idempotencyKey,
						@RequestBody TransactionRequest request);

				@PostMapping("/api/accounts/{id}/refund")
				public ResponseEntity<?> refund(@PathVariable("id") Long id,
						@RequestHeader("Idempotency-Key") String idempotencyKey,
						@RequestBody TransactionRequest request);

			}
