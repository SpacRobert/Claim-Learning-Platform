package com.claimslearning.claimsapi.claims.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "claims")
public class Claim {
    @Id private UUID id;
    @Column(name = "claim_reference", nullable = false, unique = true, length = 20)
    private String claimReference;
    @Column(name = "owner_subject", nullable = false, length = 255)
    private String ownerSubject;
    @Column(name = "policy_number", nullable = false, length = 50)
    private String policyNumber;
    @Column(name = "claimant_name", nullable = false, length = 150)
    private String claimantName;
    @Enumerated(EnumType.STRING)
    @Column(name = "claim_type", nullable = false, length = 30)
    private ClaimType claimType;
    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;
    @Column(name = "incident_description", nullable = false, length = 2000)
    private String incidentDescription;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ClaimStatus status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Claim() {}

    public Claim(UUID id, String claimReference, String ownerSubject, String policyNumber, String claimantName,
                 ClaimType claimType, LocalDate incidentDate, String incidentDescription,
                 ClaimStatus status, Instant createdAt) {
        this.id = id;
        this.claimReference = claimReference;
        this.ownerSubject = ownerSubject;
        this.policyNumber = policyNumber;
        this.claimantName = claimantName;
        this.claimType = claimType;
        this.incidentDate = incidentDate;
        this.incidentDescription = incidentDescription;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getClaimReference() { return claimReference; }
    public String getOwnerSubject() { return ownerSubject; }
    public String getPolicyNumber() { return policyNumber; }
    public String getClaimantName() { return claimantName; }
    public ClaimType getClaimType() { return claimType; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public String getIncidentDescription() { return incidentDescription; }
    public ClaimStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
