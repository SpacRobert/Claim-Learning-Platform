package com.claimslearning.claimsapi.claims.dto;

import com.claimslearning.claimsapi.claims.entity.ClaimType;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateClaimRequest(
        @NotBlank @Size(max = 50) String policyNumber,
        @NotBlank @Size(max = 150) String claimantName,
        @NotNull ClaimType claimType,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotBlank @Size(max = 2000) String incidentDescription
) {}
