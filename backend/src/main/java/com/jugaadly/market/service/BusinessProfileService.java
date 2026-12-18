package com.jugaadly.market.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.entity.BusinessProfile;
import com.jugaadly.market.repository.BusinessProfileRepository;
import com.jugaadly.market.dto.BusinessProfileRequest;
import com.jugaadly.market.dto.BusinessProfileResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BusinessProfileService {

    private final BusinessProfileRepository repo;

    @Transactional(readOnly = true)
    public BusinessProfileResponse get(Long userId) {

        return repo.findByUserId(userId)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No business profile"));
    }

    @Transactional
    public BusinessProfileResponse upsert(
            Long userId, BusinessProfileRequest r) {

        BusinessProfile p = repo.findByUserId(userId)
                .orElseGet(() -> {
                    BusinessProfile n = new BusinessProfile();
                    n.setUserId(userId);
                    return n;
                });

        p.setOrganizationName(r.organizationName().trim());
        p.setBusinessType(r.businessType());
        p.setServiceArea(r.serviceArea());
        p.setAddress(r.address());

        return toDto(repo.save(p));
    }

    private BusinessProfileResponse toDto(BusinessProfile p) {

        return new BusinessProfileResponse(
                p.getId(),
                p.getOrganizationName(),
                p.getBusinessType(),
                p.getVerificationStatus(),
                p.getServiceArea(),
                p.getAddress()
        );
    }
}