package com.jugaadly.market.event;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.jugaadly.market.entity.ExchangeRequest;

public record RealtimeEvent(

        String type,

        Object payload,

        List<Long> recipientIds

) {

    public static RealtimeEvent transaction(
            ExchangeRequest request,
            Long exchangeId,
            String reason) {

        Map<String, Object> payload = new HashMap<>();

        payload.put("requestId", request.getId());
        payload.put("exchangeId", exchangeId);
        payload.put("reason", reason);

        return new RealtimeEvent(

                "TRANSACTION_UPDATED",

                payload,

                List.of(
                        request.getBuyer().getId(),
                        request.getListing()
                                .getSupplier().getId()));
    }
}
