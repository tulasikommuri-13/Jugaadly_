package com.jugaadly.market.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.entity.BusinessDocument;
import com.jugaadly.market.entity.BusinessProfile;
import com.jugaadly.market.repository.BusinessDocumentRepository;
import com.jugaadly.market.repository.BusinessProfileRepository;
import com.jugaadly.market.enums.VerificationStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BusinessDocumentService {

    private final BusinessDocumentRepository documents;

    private final BusinessProfileRepository profiles;

    private final PrivateUploadService storage;

    @Transactional(rollbackFor = IOException.class)
    public BusinessDocument upload(
            Long userId,
            String documentType,
            MultipartFile file) throws IOException {

        BusinessProfile profile = findProfile(userId);

        Set<String> allowedTypes = Set.of(
                "GST_CERTIFICATE",
                "BUSINESS_REGISTRATION",
                "ADDRESS_PROOF",
                "OTHER"
        );

        if (!allowedTypes.contains(documentType)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid document type");
        }

        Map<?, ?> result = storage.upload(
                file,
                "jugaadly/business-documents/" + profile.getId(),
                true);

        BusinessDocument document = new BusinessDocument();

        document.setBusinessProfileId(profile.getId());
        document.setDocumentType(documentType);
        document.setPublicId((String) result.get("public_id"));
        document.setResourceType((String) result.get("resource_type"));

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {
            filename = "document";
        }

        document.setOriginalFilename(
                filename.substring(0, Math.min(filename.length(), 255)));

        profile.setVerificationStatus(VerificationStatus.PENDING);

        profiles.save(profile);

        return documents.save(document);
    }

    @Transactional(readOnly = true)
    public List<BusinessDocument> mine(Long userId) {

        BusinessProfile profile = findProfile(userId);

        return documents.findByBusinessProfileIdOrderByIdDesc(
                profile.getId());
    }

    @Transactional(readOnly = true)
    public String download(Long documentId,
                           Long userId,
                           boolean admin) {

        BusinessDocument document = documents.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found"));

        if (!admin) {

            BusinessProfile profile = findProfile(userId);

            if (!document.getBusinessProfileId().equals(profile.getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Access denied");
            }
        }

        return storage.downloadUrl(
                document.getPublicId(),
                document.getResourceType());
    }

    private BusinessProfile findProfile(Long userId) {

        return profiles.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Create a business profile first"));
    }
}