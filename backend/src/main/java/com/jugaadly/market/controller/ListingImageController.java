package com.jugaadly.market.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.jugaadly.market.entity.ListingImage;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ImageUploadService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/material-listings/{listingId}/images")
@RequiredArgsConstructor
public class ListingImageController {

    private final ImageUploadService imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ListingImage> uploadImage(
            @PathVariable Long listingId,
            @AuthenticationPrincipal AuthUser user,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        ListingImage image = imageService.uploadImage(
                listingId, user.id(), file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(image);
    }

    @GetMapping
    public ResponseEntity<List<ListingImage>> getImages(
            @PathVariable Long listingId) {

        return ResponseEntity.ok(
                imageService.getImages(listingId));
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long listingId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal AuthUser user)
            throws IOException {
        imageService.deleteImage(listingId, imageId, user.id());
        return ResponseEntity.noContent().build();
    }
}
