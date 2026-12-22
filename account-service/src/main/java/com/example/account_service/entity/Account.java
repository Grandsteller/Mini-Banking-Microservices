package com.example.account_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "accounts",
    uniqueConstraints = @UniqueConstraint(name = "uk_accounts_customer_id", columnNames = "customer_id")
)
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    @Column(name = "owner_id")
    private String ownerId;

    @Column(name = "customer_id", unique = true)
    private Long customerId;

    @Column(name = "owner_username")
    private String ownerUsername;

    protected Account() {}

    public static Account newSavings(Long customerId, String ownerUsername) {
        Account a = new Account();
        a.customerId = customerId;
        a.ownerUsername = ownerUsername;
        a.ownerId = ownerUsername;
        a.accountNumber = "ACC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        a.balance = BigDecimal.ZERO;
        return a;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public Long getCustomerId() { return customerId; }

    public String getOwnerUsername() { return ownerUsername; }
}
