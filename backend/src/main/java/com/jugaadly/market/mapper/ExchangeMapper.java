package com.jugaadly.market.mapper;

import org.springframework.stereotype.Component;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.MaterialListing;

@Component
public class ExchangeMapper {

    public ExchangeResponse toResponse(Exchange e) {

        ExchangeRequest r = e.getRequest();
        MaterialListing l = r.getListing();

        return new ExchangeResponse(

                e.getId(),
                r.getId(),
                l.getId(),
                l.getTitle(),

                r.getBuyer().getId(),
                r.getBuyer().getName(),

                l.getSupplier().getId(),
                l.getSupplier().getName(),

                e.getAgreedQty(),
                e.getPickupSlot(),
                e.getCollectionLocation(),

                e.getStatus(),

                e.getCompletedAt(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}