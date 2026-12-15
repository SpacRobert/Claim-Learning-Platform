package com.claimslearning.claimsapi.claims.dto;

import com.claimslearning.claimsapi.claims.entity.Claim;
import com.claimslearning.claimsapi.claims.entity.ClaimStatus;
import com.claimslearning.claimsapi.claims.entity.ClaimType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ClaimResponse(UUID id, String claimReference, String policyNumber,
        String claimantName, ClaimType claimType, LocalDate incidentDate,
        String incidentDescription, ClaimStatus status, Instant createdAt) {
    public static ClaimResponse from(Claim claim) {
        return new ClaimResponse(claim.getId(), claim.getClaimReference(), claim.getPolicyNumber(),
                claim.getClaimantName(), claim.getClaimType(), claim.getIncidentDate(),
                claim.getIncidentDescription(), claim.getStatus(), claim.getCreatedAt());
    }
}
