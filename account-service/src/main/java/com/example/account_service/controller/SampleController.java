package com.example.account_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.example.account_service.AccountServiceApplication;
import com.example.account_service.dto.AccountResponse;

@RestController
public class SampleController {

    private final AccountServiceApplication accountServiceApplication;

    SampleController(AccountServiceApplication accountServiceApplication) {
        this.accountServiceApplication = accountServiceApplication;
    }

	@GetMapping("/api/accounts/{id}")
    AccountResponse getAccount(@PathVariable Long id) {
		System.out.println("response is :10");
		return new AccountResponse(id);
	}
}
