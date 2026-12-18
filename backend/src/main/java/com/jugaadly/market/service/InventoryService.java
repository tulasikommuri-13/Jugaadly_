package com.jugaadly.market.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.jugaadly.market.dto.Stock;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.enums.MovementType;
import com.jugaadly.market.repository.InventoryMovementRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMovementRepository movements;

    public Stock stockOf(MaterialListing l) {

        BigDecimal reserve = movements.sumByType(
                l.getId(), MovementType.RESERVE);

        BigDecimal release = movements.sumByType(
                l.getId(), MovementType.RELEASE);

        BigDecimal complete = movements.sumByType(
                l.getId(), MovementType.COMPLETE);

        BigDecimal reserved = reserve
                .subtract(release)
                .subtract(complete);

        BigDecimal exchanged = complete;

        BigDecimal available = l.getQuantityTotal()
                .subtract(reserve)
                .add(release);

        return new Stock(
                l.getQuantityTotal(),
                available,
                reserved,
                exchanged
        );
    }
}