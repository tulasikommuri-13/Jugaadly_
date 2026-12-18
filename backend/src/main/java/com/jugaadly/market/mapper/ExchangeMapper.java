package com.jugaadly.market.mapper;

import org.springframework.stereotype.Component;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.HandoverConfirmationResponse;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.HandoverConfirmation;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.MaterialListing;

@Component
public class ExchangeMapper {

    public ExchangeResponse toResponse(
            Exchange e,
            HandoverConfirmation supplierConfirmation,
            HandoverConfirmation buyerConfirmation) {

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
                l.getUnit().name(),
                e.getAgreedUnitPrice(),
                e.getTotalAmount(),
                l.getLatitude(),
                l.getLongitude(),
                e.getPickupSlot(),
                e.getCollectionLocation(),

                toConfirmationResponse(supplierConfirmation),
                toConfirmationResponse(buyerConfirmation),

                e.getStatus(),

                e.getCompletedAt(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    private HandoverConfirmationResponse toConfirmationResponse(
            HandoverConfirmation confirmation) {
        if (confirmation == null) {
            return null;
        }
        return new HandoverConfirmationResponse(
                confirmation.getId(),
                confirmation.getConfirmedByUserId(),
                confirmation.getParticipantRole(),
                confirmation.getActualQty(),
                confirmation.getNotes(),
                confirmation.getProofUrl(),
                confirmation.getConfirmedAt());
    }
}
