package com.jugaadly.market.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.ModerationRequest;
import com.jugaadly.market.dto.Stock;
import com.jugaadly.market.entity.ListingFlag;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.entity.ModerationAction;
import com.jugaadly.market.enums.FlagStatus;
import com.jugaadly.market.enums.ListingStatus;
import com.jugaadly.market.repository.ListingFlagRepository;
import com.jugaadly.market.repository.MaterialListingRepository;
import com.jugaadly.market.repository.ModerationActionRepository;
import com.jugaadly.market.repository.UserRepository;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.event.MarketplaceEmailEvent;
import com.jugaadly.market.event.UserNotificationEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ModerationService {

    private final ModerationActionRepository actions;
    private final MaterialListingRepository listings;
    private final ListingFlagRepository flags;
    private final InventoryService inventory;
    private final NotificationService notifications;
    private final UserRepository users;
    private final ApplicationEventPublisher events;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ModerationAction moderate(
            Long listingId,
            Long adminId,
            ModerationRequest dto) {

        MaterialListing listing =
                listings.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found"));

        ListingFlag flag = null;

        if (dto.flagId() != null) {

            flag = flags.findById(dto.flagId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Flag not found"));

            if (!flag.getListingId().equals(listingId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Flag does not belong to this listing");
            }

            boolean closing = dto.actionType() == com.jugaadly.market.enums.ModerationActionType.CLEARED
                    || dto.actionType() == com.jugaadly.market.enums.ModerationActionType.DEACTIVATED
                    || dto.actionType() == com.jugaadly.market.enums.ModerationActionType.REMOVED;
            if (closing && (dto.notes() == null || dto.notes().isBlank())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Resolution remarks are required");
            }
        }

        switch (dto.actionType()) {

            case CLEARED -> {

                if (listing.getStatus() == ListingStatus.FLAGGED) {

                    Stock stock = inventory.stockOf(listing);

                    if (stock.available()
                            .compareTo(BigDecimal.ZERO) <= 0) {

                        listing.setStatus(
                                ListingStatus.UNAVAILABLE);

                    } else if (stock.reserved()
                            .compareTo(BigDecimal.ZERO) > 0) {

                        listing.setStatus(
                                ListingStatus.PARTIALLY_RESERVED);

                    } else {

                        listing.setStatus(ListingStatus.ACTIVE);
                    }
                }
            }

            case CORRECTION_REQUESTED ->
                    listing.setStatus(ListingStatus.FLAGGED);

            case DEACTIVATED, REMOVED ->
                    listing.setStatus(ListingStatus.DEACTIVATED);

            case OTHER -> {
                // Record the action without changing listing status.
            }
        }

        listings.save(listing);

        ModerationAction action = new ModerationAction();

        action.setListingId(listingId);
        action.setAdminId(adminId);
        action.setFlagId(dto.flagId());
        action.setActionType(dto.actionType());
        action.setNotes(dto.notes());

        ModerationAction saved = actions.save(action);

        if (flag != null
                && (flag.getStatus() == FlagStatus.OPEN
                || flag.getStatus() == FlagStatus.UNDER_REVIEW)) {

            switch (dto.actionType()) {

                case CLEARED ->
                        flag.setStatus(FlagStatus.DISMISSED);

                case CORRECTION_REQUESTED ->
                        flag.setStatus(FlagStatus.UNDER_REVIEW);

                case DEACTIVATED, REMOVED ->
                        flag.setStatus(FlagStatus.RESOLVED);

                case OTHER -> {
                }
            }

            flag.setReviewedAt(LocalDateTime.now());
            flag.setReviewedByAdminId(adminId);
            flag.setResolutionRemarks(dto.notes());
            flag.setResolvedAt(flag.getStatus() == FlagStatus.RESOLVED
                    || flag.getStatus() == FlagStatus.DISMISSED
                    ? LocalDateTime.now() : null);

            flags.save(flag);

            if (flag.getStatus() == FlagStatus.RESOLVED
                    || flag.getStatus() == FlagStatus.DISMISSED) {
                String message = "Listing report #" + flag.getId() + " ("
                        + flag.getReason() + ") status: " + flag.getStatus()
                        + ". Remarks: " + dto.notes();
                events.publishEvent(new UserNotificationEvent(
                        List.of(flag.getReporterId(), listing.getSupplier().getId()),
                        "Listing report update", message, "FLAG_UPDATED", flag.getId()));
                users.findById(flag.getReporterId()).map(User::getEmail)
                        .filter(email -> email != null && !email.isBlank())
                        .ifPresent(email -> events.publishEvent(new MarketplaceEmailEvent(
                                email, "Jugaadly listing report update", message)));
            }
        }

        notifications.notify(
                listing.getSupplier().getId(),
                "Listing Moderation Update",
                "Admin action: " + dto.actionType().name(),
                "LISTING_MODERATED",
                listingId);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<ModerationAction> history(Long listingId) {

        return actions
                .findByListingIdOrderByCreatedAtDesc(listingId);
    }
}
