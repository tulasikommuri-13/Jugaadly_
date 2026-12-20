package com.jugaadly.market.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.jugaadly.market.dto.AdminOverviewResponse;
import com.jugaadly.market.dto.ExchangeIssueDecisionRequest;
import com.jugaadly.market.dto.ExchangeIssueResponse;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.FlagStatus;
import com.jugaadly.market.enums.IssueStatus;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.repository.ExchangeIssueRepository;
import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ListingFlagRepository;
import com.jugaadly.market.repository.UserRepository;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ExchangeIssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminIssueController {
    private final ExchangeIssueService issues;
    private final ExchangeIssueRepository issueRepository;
    private final ListingFlagRepository flags;
    private final ExchangeRepository exchanges;
    private final UserRepository users;

    @GetMapping("/issues")
    public List<ExchangeIssueResponse> issues(
            @RequestParam(required = false) IssueStatus status) {
        return issues.all(status);
    }

    @PatchMapping("/issues/{id}")
    public ExchangeIssueResponse decide(@PathVariable Long id,
            @AuthenticationPrincipal AuthUser admin,
            @Valid @RequestBody ExchangeIssueDecisionRequest dto) {
        return issues.decide(id, admin.id(), dto);
    }

    @GetMapping("/overview")
    public AdminOverviewResponse overview() {
        return new AdminOverviewResponse(
                users.count(),
                flags.countByStatusIn(List.of(FlagStatus.OPEN, FlagStatus.UNDER_REVIEW)),
                issueRepository.countByStatusIn(List.of(IssueStatus.PENDING,
                        IssueStatus.UNDER_REVIEW)),
                exchanges.countByStatusIn(List.of(ExchangeStatus.DISPUTED,
                        ExchangeStatus.VERIFICATION_REQUIRED)),
                flags.countByStatusIn(List.of(FlagStatus.RESOLVED, FlagStatus.DISMISSED)),
                issueRepository.countByStatusIn(List.of(IssueStatus.RESOLVED,
                        IssueStatus.DISMISSED)));
    }
}
