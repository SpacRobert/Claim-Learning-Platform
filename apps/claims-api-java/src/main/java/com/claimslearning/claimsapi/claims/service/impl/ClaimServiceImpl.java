package com.claimslearning.claimsapi.claims.service.impl;

import com.claimslearning.claimsapi.claims.entity.Claim;
import com.claimslearning.claimsapi.claims.entity.ClaimStatus;
import com.claimslearning.claimsapi.claims.dto.ClaimResponse;
import com.claimslearning.claimsapi.claims.dto.CreateClaimRequest;
import com.claimslearning.claimsapi.claims.exception.ClaimNotFoundException;
import com.claimslearning.claimsapi.claims.repository.ClaimRepository;
import com.claimslearning.claimsapi.claims.service.ClaimService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
public class ClaimServiceImpl implements ClaimService {
    private final ClaimRepository claims;
    public ClaimServiceImpl(ClaimRepository claims) { this.claims = claims; }

    @Transactional
    public ClaimResponse create(CreateClaimRequest request) {
        UUID id = UUID.randomUUID();
        String reference = "CLM-" + id.toString().substring(0, 8).toUpperCase();
        Claim claim = new Claim(id, reference, "anonymous-demo-user", request.policyNumber().trim(),
                request.claimantName().trim(), request.claimType(), request.incidentDate(),
                request.incidentDescription().trim(), ClaimStatus.RECEIVED, Instant.now());
        return ClaimResponse.from(claims.save(claim));
    }

    @Transactional(readOnly = true)
    public ClaimResponse findById(UUID id) {
        return claims.findById(id).map(ClaimResponse::from)
                .orElseThrow(() -> new ClaimNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Claim requireClaim(UUID id) {
        return claims.findById(id).orElseThrow(() -> new ClaimNotFoundException(id));
    }
}
