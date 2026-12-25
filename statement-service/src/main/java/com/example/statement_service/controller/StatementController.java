package com.example.statement_service.controller;

import com.example.statement_service.dto.ActivityDto;
import com.example.statement_service.dto.StatementResponse;
import com.example.statement_service.entity.AccountActivity;
import com.example.statement_service.entity.AccountSummary;
import com.example.statement_service.repository.AccountActivityRepository;
import com.example.statement_service.repository.AccountSummaryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statements")
public class StatementController {

    private final AccountSummaryRepository summaryRepo;
    private final AccountActivityRepository activityRepo;

    public StatementController(AccountSummaryRepository summaryRepo,
                               AccountActivityRepository activityRepo) {
        this.summaryRepo = summaryRepo;
        this.activityRepo = activityRepo;
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getStatement(@PathVariable Long accountId,
                                          @AuthenticationPrincipal Jwt jwt) {
        AccountSummary summary = summaryRepo.findById(accountId).orElse(null);
        if (summary == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No statement found for accountId " + accountId));
        }

        // Ownership check: compare token's preferred_username with the read model's ownerUsername.
        // No call to account-service needed — ownership is embedded in the read model.
        String requester = jwt.getClaimAsString("preferred_username");
        if (!requester.equals(summary.getOwnerUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        List<AccountActivity> activities =
                activityRepo.findTop20ByAccountIdOrderByOccurredAtDesc(accountId);

        List<ActivityDto> activityDtos = activities.stream()
                .map(ActivityDto::from)
                .toList();

        return ResponseEntity.ok(StatementResponse.of(summary, activityDtos));
    }
}
