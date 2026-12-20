package com.jugaadly.market.service;

import java.time.LocalDateTime;
import java.util.List;
import java.io.IOException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.CreateFlagRequest;
import com.jugaadly.market.dto.FlagStatusRequest;
import com.jugaadly.market.entity.ListingFlag;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.dto.FlagResponse;
import com.jugaadly.market.enums.FlagStatus;
import com.jugaadly.market.repository.ListingFlagRepository;
import com.jugaadly.market.repository.MaterialListingRepository;
import com.jugaadly.market.repository.UserRepository;
import com.jugaadly.market.event.MarketplaceEmailEvent;
import com.jugaadly.market.event.UserNotificationEvent;
import com.jugaadly.market.enums.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlagService {

    private final ListingFlagRepository flags;
    private final MaterialListingRepository listings;
    private final UserRepository users;
    private final PrivateUploadService uploads;
    private final ApplicationEventPublisher events;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FlagResponse create(
            Long listingId,
            Long userId,
            CreateFlagRequest dto,
            MultipartFile evidence) throws IOException {

        MaterialListing listing = listings.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found"));

        if (listing.getSupplier().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You cannot report your own listing");
        }

        boolean exists =
                flags.existsByListingIdAndReporterIdAndStatusIn(
                        listingId,
                        userId,
                        List.of(
                                FlagStatus.OPEN,
                                FlagStatus.UNDER_REVIEW));

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An active flag already exists");
        }

        ListingFlag flag = new ListingFlag();

        flag.setListingId(listingId);
        flag.setReporterId(userId);
        flag.setReason(dto.reason().name());
        flag.setDetails(dto.details());
        flag.setStatus(FlagStatus.OPEN);

        if (evidence != null && !evidence.isEmpty()) {
            Map<String, Object> stored = uploads.upload(evidence,
                    "jugaadly/flag-evidence/" + listingId + "/" + userId, false);
            flag.setEvidencePublicId((String) stored.get("public_id"));
            flag.setEvidenceResourceType((String) stored.get("resource_type"));
        }

        ListingFlag saved = flags.save(flag);
        User reporter = users.findById(userId).orElseThrow();
        String summary = "Listing report #" + saved.getId() + " ("
                + saved.getReason() + ") was received. Status: OPEN.";
        events.publishEvent(new UserNotificationEvent(List.of(userId),
                "Listing report received", summary, "FLAG_CREATED", saved.getId()));
        events.publishEvent(new MarketplaceEmailEvent(reporter.getEmail(),
                "Jugaadly listing report received", summary));
        List<User> admins = users.findByRoleAndActiveTrue(Role.ADMIN);
        if (!admins.isEmpty()) {
            events.publishEvent(new UserNotificationEvent(admins.stream()
                    .map(User::getId).toList(), "New listing report", summary,
                    "FLAG_CREATED", saved.getId()));
            admins.stream().map(User::getEmail).filter(email -> email != null && !email.isBlank())
                    .forEach(email -> events.publishEvent(new MarketplaceEmailEvent(email,
                            "New Jugaadly listing report", summary)));
        }
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FlagResponse> getAll(FlagStatus status) {

        List<ListingFlag> rows = status == null
                ? flags.findAllByOrderByCreatedAtDesc()
                : flags.findByStatusOrderByCreatedAtDesc(status);
        return rows.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FlagResponse> mine(Long reporterId) {
        return flags.findByReporterIdOrderByCreatedAtDesc(reporterId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public FlagResponse updateStatus(
            Long id,
            Long adminId,
            FlagStatusRequest dto) {

        ListingFlag flag = flags.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Flag not found"));

        if (flag.getStatus() == dto.status()) {
            return toResponse(flag);
        }

        if (flag.getStatus() == FlagStatus.RESOLVED
                || flag.getStatus() == FlagStatus.DISMISSED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Flag is already closed");
        }

        if (dto.status() == FlagStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid flag status transition");
        }

        String remarks = dto.resolutionRemarks() == null
                ? null : dto.resolutionRemarks().trim();
        if ((dto.status() == FlagStatus.RESOLVED
                || dto.status() == FlagStatus.DISMISSED)
                && (remarks == null || remarks.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Resolution remarks are required");
        }

        flag.setStatus(dto.status());
        flag.setReviewedAt(LocalDateTime.now());
        flag.setReviewedByAdminId(adminId);
        flag.setResolutionRemarks(remarks);
        flag.setResolvedAt(dto.status() == FlagStatus.RESOLVED
                || dto.status() == FlagStatus.DISMISSED ? LocalDateTime.now() : null);

        flags.save(flag);
        MaterialListing listing = listings.findById(flag.getListingId()).orElseThrow();
        String message = "Listing report #" + flag.getId() + " (" + flag.getReason()
                + ") status: " + flag.getStatus() + ". Remarks: "
                + (remarks == null ? "No resolution remarks." : remarks);
        events.publishEvent(new UserNotificationEvent(List.of(flag.getReporterId(),
                listing.getSupplier().getId()), "Listing report update", message,
                "FLAG_UPDATED", flag.getId()));
        users.findById(flag.getReporterId()).map(User::getEmail)
                .filter(email -> email != null && !email.isBlank())
                .ifPresent(email -> events.publishEvent(new MarketplaceEmailEvent(email,
                        "Jugaadly listing report update", message)));
        return toResponse(flag);
    }

    @Transactional(readOnly = true)
    public String evidenceUrl(Long id, Long userId, boolean admin) {
        ListingFlag flag = flags.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));
        if (!admin && !flag.getReporterId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        if (flag.getEvidencePublicId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evidence not found");
        }
        return uploads.downloadUrl(flag.getEvidencePublicId(), flag.getEvidenceResourceType());
    }

    private FlagResponse toResponse(ListingFlag flag) {
        MaterialListing listing = listings.findById(flag.getListingId()).orElse(null);
        User reporter = users.findById(flag.getReporterId()).orElse(null);
        User supplier = listing == null ? null : listing.getSupplier();
        return new FlagResponse(flag.getId(), flag.getListingId(),
                listing == null ? null : listing.getTitle(),
                supplier == null ? null : supplier.getId(),
                supplier == null ? null : supplier.getName(),
                flag.getReporterId(), reporter == null ? null : reporter.getName(),
                flag.getReason(), flag.getDetails(), flag.getStatus(),
                flag.getEvidencePublicId() != null, flag.getCreatedAt(),
                flag.getReviewedAt(), flag.getReviewedByAdminId(),
                flag.getResolutionRemarks());
    }
}
