package com.jugaadly.market.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.HandoverConfirmation;
import com.jugaadly.market.enums.ParticipantRole;

public interface HandoverConfirmationRepository
        extends JpaRepository<HandoverConfirmation, Long> {

    List<HandoverConfirmation> findByExchangeId(Long exchangeId);

    Optional<HandoverConfirmation>
        findByExchangeIdAndParticipantRole(
            Long exchangeId,
            ParticipantRole participantRole
        );

    boolean existsByExchangeIdAndParticipantRole(
        Long exchangeId,
        ParticipantRole participantRole
    );
}