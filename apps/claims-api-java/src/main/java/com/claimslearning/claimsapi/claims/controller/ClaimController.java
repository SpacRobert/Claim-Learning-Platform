package com.claimslearning.claimsapi.claims.controller;

import com.claimslearning.claimsapi.claims.dto.ClaimResponse;
import com.claimslearning.claimsapi.claims.dto.CreateClaimRequest;
import com.claimslearning.claimsapi.claims.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/claims")
public class ClaimController {
    private final ClaimService claims;
    public ClaimController(ClaimService claims) { this.claims = claims; }

    @PostMapping
    public ResponseEntity<ClaimResponse> create(@Valid @RequestBody CreateClaimRequest request) {
        ClaimResponse response = claims.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ClaimResponse findById(@PathVariable UUID id) { return claims.findById(id); }
}
