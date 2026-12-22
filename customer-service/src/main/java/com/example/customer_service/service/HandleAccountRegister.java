package com.example.customer_service.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.customer_service.dto.Customer;
import com.example.customer_service.dto.CustomerRegisteredEvent;
import com.example.customer_service.entity.CustomerEntity;
import com.example.customer_service.entity.OutboxEvent;
import com.example.customer_service.repository.CustomerRepository;
import com.example.customer_service.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class HandleAccountRegister {

    private final CustomerRepository customerRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;

    public HandleAccountRegister(CustomerRepository customerRepo,
                                 OutboxEventRepository outboxRepo,
                                 ObjectMapper objectMapper) {
        this.customerRepo = customerRepo;
        this.outboxRepo   = outboxRepo;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CustomerEntity register(Customer request) {
        CustomerEntity customer = CustomerEntity.pending(request.getUsername(), request.getFullName());
        customer = customerRepo.save(customer);

        CustomerRegisteredEvent event = new CustomerRegisteredEvent(
                UUID.randomUUID().toString(),
                "CustomerRegistered",
                Instant.now().toString(),
                customer.getId(),
                customer.getUsername(),
                customer.getFullName()
        );

        outboxRepo.save(OutboxEvent.of(
                "CustomerRegistered",
                String.valueOf(customer.getId()),
                String.valueOf(customer.getId()),   // partition key = customerId
                toJson(event)
        ));

        return customer;
    }

    private String toJson(CustomerRegisteredEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize CustomerRegistered event", e);
        }
    }
}
