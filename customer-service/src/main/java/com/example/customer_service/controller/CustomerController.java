package com.example.customer_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.customer_service.dto.Customer;
import com.example.customer_service.entity.CustomerEntity;
import com.example.customer_service.service.HandleAccountRegister;

@RestController
public class CustomerController {

    private final HandleAccountRegister registrationService;

    public CustomerController(HandleAccountRegister registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/api/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerEntity registerAccount(@RequestBody Customer customer) {
        return registrationService.register(customer);
    }
}
