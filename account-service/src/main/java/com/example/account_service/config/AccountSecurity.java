package com.example.account_service.config;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.example.account_service.entity.Account;
import com.example.account_service.repository.AccountRepository;

@Component("accountSecurity")
public class AccountSecurity {

    private final AccountRepository accountRepository;

    public AccountSecurity(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public boolean isOwner(Long accountId, Authentication authentication) {
        return accountRepository.findById(accountId)
                .map(Account::getOwnerId)
                .map(ownerId -> ownerId.equals(authentication.getName()))
                .orElse(false);
    }
}
