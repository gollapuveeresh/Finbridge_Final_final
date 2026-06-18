package com.finbridge.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ProposalResponse(
    UUID id,
    UUID leadId,
    UUID clientId,
    String clientName,
    UUID consultantId,
    String consultantName,
    String department,
    String title,
    String summary,
    Map<String, Object> details,
    String status,
    String clientFeedback,
    Instant validUntil,
    Instant createdAt
) {}
