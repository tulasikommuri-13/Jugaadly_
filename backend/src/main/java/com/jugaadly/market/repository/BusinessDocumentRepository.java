package com.jugaadly.market.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.BusinessDocument;

public interface BusinessDocumentRepository
        extends JpaRepository<BusinessDocument, Long> {

    List<BusinessDocument>
        findByBusinessProfileIdOrderByIdDesc(Long businessProfileId);
}