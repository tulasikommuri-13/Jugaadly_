package com.jugaadly.market.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.CreateFlagRequest;
import com.jugaadly.market.dto.FlagStatusRequest;
import com.jugaadly.market.entity.ListingFlag;
import com.jugaadly.market.enums.FlagStatus;
import com.jugaadly.market.repository.ListingFlagRepository;
import com.jugaadly.market.repository.MaterialListingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlagService {

    private final ListingFlagRepository flags;
    private final MaterialListingRepository listings;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ListingFlag create(
            Long listingId,
            Long userId,
            CreateFlagRequest dto) {

        listings.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found"));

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

        return flags.save(flag);
    }

    @Transactional(readOnly = true)
    public List<ListingFlag> getAll(FlagStatus status) {

        if (status == null) {
            return flags.findAllByOrderByCreatedAtDesc();
        }

        return flags.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    public ListingFlag updateStatus(
            Long id,
            FlagStatusRequest dto) {

        ListingFlag flag = flags.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Flag not found"));

        if (flag.getStatus() == dto.status()) {
            return flag;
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

        flag.setStatus(dto.status());
        flag.setReviewedAt(LocalDateTime.now());

        return flags.save(flag);
    }
}
