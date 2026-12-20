package com.jugaadly.market.controller;
import java.io.IOException;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.jugaadly.market.dto.*;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
@RestController @RequiredArgsConstructor
public class ComplaintController {
 private final ComplaintService service;
 @PostMapping(value="/api/complaints",consumes=MediaType.APPLICATION_JSON_VALUE)
 public ResponseEntity<ComplaintResponse> create(@AuthenticationPrincipal AuthUser me,@Valid @RequestBody ComplaintRequest data)throws IOException{return ResponseEntity.status(201).body(service.create(me.id(),data,null));}
 @PostMapping(value="/api/complaints",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ResponseEntity<ComplaintResponse> upload(@AuthenticationPrincipal AuthUser me,@Valid @RequestPart("data") ComplaintRequest data,@RequestPart(value="evidence",required=false) MultipartFile evidence)throws IOException{return ResponseEntity.status(201).body(service.create(me.id(),data,evidence));}
 @GetMapping("/api/complaints/mine") public List<ComplaintResponse> mine(@AuthenticationPrincipal AuthUser me){return service.mine(me.id());}
 @GetMapping("/api/admin/complaints") public List<ComplaintResponse> all(@RequestParam(required=false) String status){return service.all(status);}
 @PatchMapping("/api/admin/complaints/{id}") public ComplaintResponse decide(@PathVariable Long id,@AuthenticationPrincipal AuthUser me,@Valid @RequestBody ComplaintDecisionRequest data){return service.decide(id,me.id(),data);}
 @GetMapping("/api/admin/complaints/{id}/evidence") public ResponseEntity<Map<String,String>> evidence(@PathVariable Long id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("url",service.evidence(id)));}
}
