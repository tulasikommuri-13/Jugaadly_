package com.jugaadly.market.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.CreateExchangeIssueRequest;
import com.jugaadly.market.dto.ExchangeIssueDecisionRequest;
import com.jugaadly.market.dto.ExchangeIssueResponse;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeIssue;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.IssueStatus;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.event.MarketplaceEmailEvent;
import com.jugaadly.market.event.UserNotificationEvent;
import com.jugaadly.market.repository.ExchangeIssueRepository;
import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExchangeIssueService {
    private static final List<IssueStatus> ACTIVE =
            List.of(IssueStatus.PENDING, IssueStatus.UNDER_REVIEW);

    private final ExchangeIssueRepository issues;
    private final ExchangeRepository exchanges;
    private final UserRepository users;
    private final PrivateUploadService uploads;
    private final ApplicationEventPublisher events;

    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = IOException.class)
    public ExchangeIssueResponse create(Long exchangeId, Long reporterId,
            CreateExchangeIssueRequest dto, MultipartFile evidence) throws IOException {
        Exchange exchange = exchanges.findByIdForUpdate(exchangeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Exchange not found"));
        ExchangeRequest request = exchange.getRequest();
        Long buyerId = request.getBuyer().getId();
        Long supplierId = request.getListing().getSupplier().getId();
        requireParticipant(reporterId, buyerId, supplierId);
        if (exchange.getStatus() != ExchangeStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Issues can be raised only after an exchange is completed");
        }
        if (issues.existsByExchangeIdAndReporterIdAndStatusIn(
                exchangeId, reporterId, ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already have an unresolved issue for this exchange");
        }

        ExchangeIssue issue = new ExchangeIssue();
        issue.setExchangeId(exchangeId);
        issue.setReporterId(reporterId);
        issue.setIssueType(dto.issueType());
        issue.setDescription(dto.description().trim());
        if (evidence != null && !evidence.isEmpty()) {
            Map<String, Object> stored = uploads.upload(evidence,
                    "jugaadly/exchange-issues/" + exchangeId + "/" + reporterId,
                    false);
            issue.setEvidencePublicId((String) stored.get("public_id"));
            issue.setEvidenceResourceType((String) stored.get("resource_type"));
        }
        ExchangeIssue saved = issues.save(issue);
        String message = message(saved, "PENDING", "Your issue was received.");
        notifyAfterCommit(List.of(reporterId), "Issue received", message,
                "ISSUE_RAISED", saved.getId());
        User reporter = users.findById(reporterId).orElseThrow();
        email(reporter.getEmail(), "Jugaadly issue received", message);

        List<User> admins = users.findByRoleAndActiveTrue(Role.ADMIN);
        if (!admins.isEmpty()) {
            notifyAfterCommit(admins.stream().map(User::getId).toList(),
                    "New exchange issue", message, "ISSUE_RAISED", saved.getId());
            admins.stream().map(User::getEmail).forEach(address -> email(address,
                    "New Jugaadly exchange issue", message));
        }
        return toResponse(saved, exchange);
    }

    @Transactional(readOnly = true)
    public List<ExchangeIssueResponse> mine(Long userId) {
        return issues.findByReporterIdOrderByCreatedAtDesc(userId).stream()
                .map(issue -> toResponse(issue, findExchange(issue.getExchangeId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExchangeIssueResponse> forExchange(Long exchangeId, Long userId) {
        Exchange exchange = findExchange(exchangeId);
        ExchangeRequest request = exchange.getRequest();
        requireParticipant(userId, request.getBuyer().getId(),
                request.getListing().getSupplier().getId());
        return issues.findByExchangeIdOrderByCreatedAtDesc(exchangeId).stream()
                .map(issue -> toResponse(issue, exchange)).toList();
    }

    @Transactional(readOnly = true)
    public List<ExchangeIssueResponse> all(IssueStatus status) {
        List<ExchangeIssue> rows = status == null
                ? issues.findAllByOrderByCreatedAtDesc()
                : issues.findByStatusOrderByCreatedAtDesc(status);
        return rows.stream().map(issue -> toResponse(issue,
                findExchange(issue.getExchangeId()))).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeIssueResponse decide(Long id, Long adminId,
            ExchangeIssueDecisionRequest dto) {
        ExchangeIssue issue = issues.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Issue not found"));
        if (issue.getStatus() == IssueStatus.RESOLVED
                || issue.getStatus() == IssueStatus.DISMISSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Issue is already closed");
        }
        if (dto.status() == IssueStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid issue status transition");
        }
        String remarks = dto.resolutionRemarks().trim();
        issue.setStatus(dto.status());
        issue.setReviewedByAdminId(adminId);
        issue.setResolutionRemarks(remarks);
        issue.setResolvedAt(dto.status() == IssueStatus.RESOLVED
                || dto.status() == IssueStatus.DISMISSED
                ? LocalDateTime.now() : null);
        issues.save(issue);

        Exchange exchange = findExchange(issue.getExchangeId());
        ExchangeRequest request = exchange.getRequest();
        List<Long> recipients = List.of(request.getBuyer().getId(),
                request.getListing().getSupplier().getId());
        String message = message(issue, dto.status().name(), remarks);
        notifyAfterCommit(recipients, "Exchange issue update", message,
                "ISSUE_UPDATED", issue.getId());
        for (Long recipient : recipients) {
            users.findById(recipient).map(User::getEmail)
                    .filter(address -> address != null && !address.isBlank())
                    .ifPresent(address -> email(address,
                            "Jugaadly exchange issue update", message));
        }
        return toResponse(issue, exchange);
    }

    @Transactional(readOnly = true)
    public String evidenceUrl(Long issueId, Long userId, boolean admin) {
        ExchangeIssue issue = issues.findById(issueId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Issue not found"));
        if (!admin) {
            Exchange exchange = findExchange(issue.getExchangeId());
            ExchangeRequest request = exchange.getRequest();
            requireParticipant(userId, request.getBuyer().getId(),
                    request.getListing().getSupplier().getId());
        }
        if (issue.getEvidencePublicId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evidence not found");
        }
        return uploads.downloadUrl(issue.getEvidencePublicId(),
                issue.getEvidenceResourceType());
    }

    private Exchange findExchange(Long id) {
        return exchanges.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Exchange not found"));
    }

    private void requireParticipant(Long userId, Long buyerId, Long supplierId) {
        if (!buyerId.equals(userId) && !supplierId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only exchange participants can view or raise an issue");
        }
    }

    private void notifyAfterCommit(List<Long> recipients, String title,
            String message, String type, Long id) {
        events.publishEvent(new UserNotificationEvent(recipients, title,
                message, type, id));
    }

    private void email(String recipient, String subject, String body) {
        if (recipient != null && !recipient.isBlank()) {
            events.publishEvent(new MarketplaceEmailEvent(recipient, subject, body));
        }
    }

    private String message(ExchangeIssue issue, String status, String remarks) {
        return "Issue #" + issue.getId() + " (" + issue.getIssueType()
                + ") status: " + status + ". " + remarks;
    }

    private ExchangeIssueResponse toResponse(ExchangeIssue issue, Exchange exchange) {
        ExchangeRequest request = exchange.getRequest();
        MaterialListing listing = request.getListing();
        User reporter = users.findById(issue.getReporterId()).orElse(null);
        return new ExchangeIssueResponse(issue.getId(), issue.getExchangeId(),
                issue.getReporterId(), reporter == null ? null : reporter.getName(),
                request.getBuyer().getId(), request.getBuyer().getName(),
                listing.getSupplier().getId(), listing.getSupplier().getName(),
                listing.getId(), listing.getTitle(), issue.getIssueType(),
                issue.getDescription(), issue.getEvidencePublicId() != null,
                issue.getStatus(), issue.getReviewedByAdminId(),
                issue.getResolutionRemarks(), issue.getCreatedAt(), issue.getResolvedAt());
    }
}
