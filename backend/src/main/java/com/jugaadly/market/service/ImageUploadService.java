package com.jugaadly.market.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.cloudinary.Cloudinary;
import com.jugaadly.market.entity.ListingImage;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.repository.ListingImageRepository;
import com.jugaadly.market.repository.MaterialListingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImageUploadService {

    private final ObjectProvider<Cloudinary> cloudinaryProvider;
    private final ListingImageRepository imageRepository;
    private final MaterialListingRepository listingRepository;

    @Transactional
    public ListingImage uploadImage(Long listingId,
                                    Long userId,
                                    MultipartFile file)
                                    throws IOException {

        MaterialListing listing = listingRepository
                .findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        if (!listing.getSupplier().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the listing owner can upload images");
        }

        if (file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Image is required");
        }

        Set<String> allowedTypes = Set.of(
                "image/jpeg",
                "image/png",
                "image/webp"
        );

        if (file.getContentType() == null ||
                !allowedTypes.contains(file.getContentType())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPEG, PNG and WEBP images are allowed");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum image size is 5MB");
        }

        Map<?, ?> result = cloudinary().uploader().upload(
                file.getBytes(),
                Map.of(
                        "folder", "jugaadly/listings/" + listingId,
                        "resource_type", "image",
                        "allowed_formats", List.of("jpg", "jpeg", "png", "webp")
                )
        );

        String imageUrl = (String) result.get("secure_url");

        ListingImage image = new ListingImage();

        image.setListingId(listingId);
        image.setFileUrl(imageUrl);
        image.setPublicId((String) result.get("public_id"));

        return imageRepository.save(image);
    }

    @Transactional
    public void deleteImage(Long listingId, Long imageId, Long userId)
            throws IOException {
        MaterialListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing not found"));
        if (!listing.getSupplier().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the listing owner can delete images");
        }
        ListingImage image = imageRepository.findByIdAndListingId(imageId, listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing image not found"));
        if (image.getPublicId() == null || image.getPublicId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This older image has no stored Cloudinary deletion identifier");
        }
        Map<?, ?> result = cloudinary().uploader().destroy(
                image.getPublicId(), Map.of("invalidate", true));
        if (!"ok".equals(result.get("result"))
                && !"not found".equals(result.get("result"))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Cloudinary did not confirm image deletion");
        }
        imageRepository.delete(image);
    }

    public List<ListingImage> getImages(Long listingId) {

        return imageRepository
                .findByListingIdOrderByIdAsc(listingId);
    }

    private Cloudinary cloudinary() {
        Cloudinary cloudinary = cloudinaryProvider.getIfAvailable();
        if (cloudinary == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Image storage is unavailable until Cloudinary is configured");
        }
        return cloudinary;
    }
}
