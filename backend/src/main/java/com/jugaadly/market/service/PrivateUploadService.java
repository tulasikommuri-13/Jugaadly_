package com.jugaadly.market.service;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.cloudinary.Cloudinary;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrivateUploadService {

    private final ObjectProvider<Cloudinary> cloudinaryProvider;

    public Map<String, Object> upload(
            MultipartFile file,
            String folder,
            boolean allowPdf) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File is required");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum file size is 5 MB");
        }

        List<String> allowedTypes = allowPdf
                ? List.of(
                        "image/jpeg",
                        "image/png",
                        "application/pdf")
                : List.of(
                        "image/jpeg",
                        "image/png",
                        "image/webp");

        List<String> allowedFormats = allowPdf
                ? List.of("jpg", "jpeg", "png", "pdf")
                : List.of("jpg", "jpeg", "png", "webp");

        if (file.getContentType() == null ||
                !allowedTypes.contains(file.getContentType())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported file type");
        }

        String publicId = folder + "/" + UUID.randomUUID();

        Map<?, ?> result = cloudinary().uploader().upload(
                file.getBytes(),
                Map.of(
                        "public_id", publicId,
                        "resource_type", "image",
                        "type", "authenticated",
                        "allowed_formats", allowedFormats,
                        "overwrite", false
                )
        );

        return Map.of(
                "public_id", result.get("public_id"),
                "resource_type", result.get("resource_type"),
                "format", result.get("format")
        );
    }

    public String downloadUrl(
            String publicId,
            String resourceType) {

        Cloudinary cloudinary = cloudinary();

        try {

            Map<?, ?> asset = cloudinary.api().resource(
                    publicId,
                    Map.of(
                            "resource_type", resourceType,
                            "type", "authenticated"
                    )
            );

            String format = (String) asset.get("format");

            if (format == null || format.isBlank()) {
                throw new IllegalStateException(
                        "Asset format unavailable");
            }

            return cloudinary.privateDownload(
                    publicId,
                    format,
                    Map.of(
                            "resource_type", resourceType,
                            "type", "authenticated",
                            "attachment", true,
                            "expires_at",
                            Instant.now().getEpochSecond() + 300
                    )
            );

        } catch (Exception e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to generate secure download URL",
                    e);
        }
    }

    private Cloudinary cloudinary() {
        Cloudinary client = cloudinaryProvider.getIfAvailable();
        if (client == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Private uploads are unavailable until Cloudinary is configured");
        }
        return client;
    }
}
