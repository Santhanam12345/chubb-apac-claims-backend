package com.chubb.claims.api.dto;

import com.chubb.claims.domain.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ClaimResponse(Long id, String claimNumber, Long claimantId, ClaimType claimType,
        String market, String currency, LocalDate incidentDate, String description,
        BigDecimal estimatedLoss, BigDecimal approvedAmount, ClaimStatus status,
        Long assignedOfficerId, String decisionReason, LocalDateTime createdAt, LocalDateTime updatedAt)
{
    public static ClaimResponse from(Claim c)
    {
        return new ClaimResponse(c.getId(), c.getClaimNumber(), c.getClaimantId(), c.getClaimType(),
                c.getMarket(), c.getCurrency(), c.getIncidentDate(), c.getDescription(),
                c.getEstimatedLoss(), c.getApprovedAmount(), c.getStatus(), c.getAssignedOfficerId(),
                c.getDecisionReason(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
