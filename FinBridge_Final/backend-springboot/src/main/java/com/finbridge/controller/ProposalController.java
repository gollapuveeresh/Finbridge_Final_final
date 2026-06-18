package com.finbridge.controller;

import com.finbridge.dto.*;
import com.finbridge.entity.User;
import com.finbridge.service.ProposalService;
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

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/proposals")
@RequiredArgsConstructor
@Tag(name = "Proposals", description = "Proposal lifecycle management")
public class ProposalController {

    private final ProposalService proposalService;
    private final DtoMapper mapper;

    @GetMapping
    @Operation(summary = "Get proposals for current user with pagination")
    public ResponseEntity<Page<ProposalResponse>> getAll(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(proposalService.getAll(user, pageable)
                .map(mapper::toProposalResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get proposal by ID")
    public ResponseEntity<ProposalResponse> getOne(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toProposalResponse(proposalService.getById(id)));
    }

    @PostMapping
    @Operation(summary = "Create proposal")
    public ResponseEntity<ProposalResponse> create(@Valid @RequestBody ProposalRequest request,
                                                    @AuthenticationPrincipal User user) {
        log.info("Creating proposal: {} by consultant {}", request.title(), user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toProposalResponse(proposalService.create(request, user)));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update proposal")
    public ResponseEntity<ProposalResponse> update(@PathVariable UUID id,
                                                    @RequestBody ProposalRequest request) {
        log.info("Updating proposal: {}", id);
        return ResponseEntity.ok(mapper.toProposalResponse(proposalService.update(id, request)));
    }

    @PatchMapping("/{id}/decision")
    @Operation(summary = "Client approves/rejects/requests changes on proposal")
    public ResponseEntity<ProposalResponse> decision(@PathVariable UUID id,
                                                      @Valid @RequestBody ProposalDecisionRequest request) {
        log.info("Proposal decision: {} -> {}", id, request.status());
        return ResponseEntity.ok(mapper.toProposalResponse(
                proposalService.updateStatus(id, request.status(), request.feedback())));
    }
}
