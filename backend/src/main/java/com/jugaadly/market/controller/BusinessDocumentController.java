package com.jugaadly.market.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.jugaadly.market.entity.BusinessDocument;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.BusinessDocumentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/business-documents")
@RequiredArgsConstructor
public class BusinessDocumentController {

    private final BusinessDocumentService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusinessDocument> upload(
            @AuthenticationPrincipal AuthUser me,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.upload(me.id(), documentType, file));
    }

    @GetMapping("/mine")
    public List<BusinessDocument> mine(
            @AuthenticationPrincipal AuthUser me) {

        return service.mine(me.id());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Map<String, String>> download(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        String url = service.download(
                id,
                me.id(),
                me.role() == Role.ADMIN);

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(Map.of("url", url));
    }
}