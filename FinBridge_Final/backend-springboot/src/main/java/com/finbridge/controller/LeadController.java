package com.finbridge.controller;

import com.finbridge.dto.*;
import com.finbridge.entity.Lead;
import com.finbridge.entity.User;
import com.finbridge.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/leads")
@RequiredArgsConstructor
@Tag(name = "Leads", description = "CRM Lead management")
public class LeadController {

    private final LeadService leadService;
    private final DtoMapper mapper;

    @PostMapping("/capture")
    @Operation(summary = "Public lead capture from website form")
    public ResponseEntity<LeadResponse> capture(@Valid @RequestBody LeadRequest request) {
        log.info("Lead captured from website: {}", request.email());
        Lead lead = leadService.create(mapper.toLead(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toLeadResponse(lead));
    }

    @GetMapping
    @Operation(summary = "Get all leads with pagination and optional department filter")
    public ResponseEntity<Page<LeadResponse>> getAll(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(leadService.getAll(department, status, pageable)
                .map(mapper::toLeadResponse));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get lead pipeline stats")
    public ResponseEntity<Map<String, Long>> stats() {
        return ResponseEntity.ok(leadService.getStats());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get lead by ID")
    public ResponseEntity<LeadResponse> getOne(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toLeadResponse(leadService.getById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new lead")
    public ResponseEntity<LeadResponse> create(@Valid @RequestBody LeadRequest request) {
        log.info("Creating lead: {}", request.email());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toLeadResponse(leadService.create(mapper.toLead(request))));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update lead")
    public ResponseEntity<LeadResponse> update(@PathVariable UUID id,
                                                @RequestBody LeadRequest request) {
        log.info("Updating lead: {}", id);
        return ResponseEntity.ok(mapper.toLeadResponse(
                leadService.update(id, mapper.toLead(request))));
    }

    @PostMapping("/{id}/notes")
    @Operation(summary = "Add note to lead")
    public ResponseEntity<LeadResponse> addNote(@PathVariable UUID id,
                                                 @RequestBody Map<String, String> body,
                                                 @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(mapper.toLeadResponse(
                leadService.addNote(id, body.get("text"), user.getName())));
    }

    @PostMapping("/{id}/convert")
    @Operation(summary = "Convert lead to client")
    public ResponseEntity<LeadResponse> convert(@PathVariable UUID id) {
        log.info("Converting lead to client: {}", id);
        return ResponseEntity.ok(mapper.toLeadResponse(leadService.convertToClient(id)));
    }
}
