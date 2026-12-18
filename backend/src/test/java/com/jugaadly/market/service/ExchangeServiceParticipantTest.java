package com.jugaadly.market.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.HandoverRequest;
import com.jugaadly.market.dto.ScheduleRequest;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.HandoverConfirmation;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.ParticipantRole;
import com.jugaadly.market.mapper.ExchangeMapper;
import com.jugaadly.market.service.NotificationService;
import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ExchangeRequestRepository;
import com.jugaadly.market.repository.HandoverConfirmationRepository;
import com.jugaadly.market.repository.InventoryMovementRepository;
import com.jugaadly.market.repository.MaterialListingRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ExchangeServiceParticipantTest {

    private static final long EXCHANGE_ID = 51L;
    private static final long REQUEST_ID = 71L;
    private static final long BUYER_ID = 101L;
    private static final long SUPPLIER_ID = 202L;

    @Mock ExchangeRepository exchanges;
    @Mock ExchangeRequestRepository requests;
    @Mock MaterialListingRepository listings;
    @Mock HandoverConfirmationRepository confirmations;
    @Mock InventoryMovementRepository movements;
    @Mock InventoryService inventory;
    @Mock ExchangeMapper mapper;
    @Mock EntityManager entityManager;
    @Mock NotificationService notifications;

    @InjectMocks ExchangeService service;

    Exchange exchange;
    ExchangeRequest request;
    MaterialListing listing;
    User supplier;
    User buyer;

    @BeforeEach
    void setUp() {
        exchange = org.mockito.Mockito.mock(Exchange.class);
        request = org.mockito.Mockito.mock(ExchangeRequest.class);
        listing = org.mockito.Mockito.mock(MaterialListing.class);
        supplier = org.mockito.Mockito.mock(User.class);
        buyer = org.mockito.Mockito.mock(User.class);

        when(exchange.getId()).thenReturn(EXCHANGE_ID);
        when(exchange.getRequest()).thenReturn(request);
        when(exchange.getAgreedQty()).thenReturn(new BigDecimal("3.000"));
        when(request.getId()).thenReturn(REQUEST_ID);
        when(request.getListing()).thenReturn(listing);
        when(request.getBuyer()).thenReturn(buyer);
        when(request.isParticipant(BUYER_ID)).thenReturn(true);
        when(request.isParticipant(SUPPLIER_ID)).thenReturn(true);
        when(listing.getSupplier()).thenReturn(supplier);
        when(supplier.getId()).thenReturn(SUPPLIER_ID);
        when(buyer.getId()).thenReturn(BUYER_ID);
        when(exchanges.findById(EXCHANGE_ID)).thenReturn(Optional.of(exchange));
        when(requests.findByIdForUpdate(REQUEST_ID)).thenReturn(Optional.of(request));
    }

    @Test
    void buyerCannotSchedulePickup() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.schedule(EXCHANGE_ID, BUYER_ID,
                        new ScheduleRequest(LocalDateTime.now().plusDays(1), "Dock 1")));

        assertEquals(403, error.getStatusCode().value());
    }

    @Test
    void supplierCanSchedulePickup() {
        when(exchange.getStatus()).thenReturn(ExchangeStatus.SCHEDULE_PENDING);
        when(confirmations.findByExchangeIdAndParticipantRole(
                EXCHANGE_ID, ParticipantRole.SUPPLIER)).thenReturn(Optional.empty());
        when(confirmations.findByExchangeIdAndParticipantRole(
                EXCHANGE_ID, ParticipantRole.BUYER)).thenReturn(Optional.empty());

        service.schedule(EXCHANGE_ID, SUPPLIER_ID,
                new ScheduleRequest(LocalDateTime.now().plusDays(1), "Dock 1"));

        verify(exchange).setStatus(ExchangeStatus.SCHEDULED);
        verify(exchanges).save(exchange);
    }

    @Test
    void confirmationRoleIsDerivedFromExchangeParticipantId() {
        when(exchange.getStatus()).thenReturn(ExchangeStatus.SCHEDULED);
        when(listing.getId()).thenReturn(88L);
        when(listings.findByIdForUpdate(88L)).thenReturn(Optional.of(listing));
        when(confirmations.existsByExchangeIdAndParticipantRole(
                EXCHANGE_ID, ParticipantRole.BUYER)).thenReturn(false);
        when(confirmations.findByExchangeId(EXCHANGE_ID))
                .thenReturn(List.of(org.mockito.Mockito.mock(HandoverConfirmation.class)));
        when(confirmations.findByExchangeIdAndParticipantRole(
                EXCHANGE_ID, ParticipantRole.SUPPLIER)).thenReturn(Optional.empty());
        when(confirmations.findByExchangeIdAndParticipantRole(
                EXCHANGE_ID, ParticipantRole.BUYER)).thenReturn(Optional.empty());

        service.handover(EXCHANGE_ID, BUYER_ID,
                new HandoverRequest(new BigDecimal("2.000"), "Received", null));

        ArgumentCaptor<HandoverConfirmation> saved =
                ArgumentCaptor.forClass(HandoverConfirmation.class);
        verify(confirmations).saveAndFlush(saved.capture());
        assertEquals(ParticipantRole.BUYER, saved.getValue().getParticipantRole());
        assertEquals(BUYER_ID, saved.getValue().getConfirmedByUserId());
    }
}
