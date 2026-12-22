package com.example.transaction_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import com.example.transaction_service.dto.AccountResponse;
import com.example.transaction_service.service.AccountGateway;

@Component("accountSecurity")
public class AccountSecurity {

    private final AccountGateway accountGateway;

    public AccountSecurity(AccountGateway accountGateway) {
        this.accountGateway = accountGateway;
    }

    public boolean isOwner(Long accountId, Authentication authentication) {
        if (accountId == null || authentication == null) {
            return false;
        }

        String subject = extractSubject(authentication);
        if (subject == null) {
            return false;
        }

        try {
            AccountResponse account = accountGateway.getAccount(accountId);
            return subject.equals(account.getOwnerId());
        } catch (Exception e) {
            // Account service unavailable or account not found — deny access
            return false;
        }
    }

    private String extractSubject(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
        	// transaction-service AccountSecurity
        	return jwtAuth.getToken().getClaimAsString("preferred_username");
        }
        return null;
    }
}
