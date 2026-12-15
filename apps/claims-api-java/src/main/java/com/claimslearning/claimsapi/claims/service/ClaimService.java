package com.claimslearning.claimsapi.claims.service;

import com.claimslearning.claimsapi.claims.dto.ClaimResponse;
import com.claimslearning.claimsapi.claims.dto.CreateClaimRequest;
import com.claimslearning.claimsapi.claims.entity.Claim;
import java.util.UUID;

public interface ClaimService {
    ClaimResponse create(CreateClaimRequest request);
    ClaimResponse findById(UUID id);
    Claim requireClaim(UUID id);
}
