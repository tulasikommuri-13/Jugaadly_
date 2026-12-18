package com.jugaadly.market.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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

    private final Cloudinary cloudinary;
    private final ListingImageRepository imageRepository;
    private final MaterialListingRepository listingRepository;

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

        Map<?, ?> result = cloudinary.uploader().upload(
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

        return imageRepository.save(image);
    }

    public List<ListingImage> getImages(Long listingId) {

        return imageRepository
                .findByListingIdOrderByIdAsc(listingId);
    }
}