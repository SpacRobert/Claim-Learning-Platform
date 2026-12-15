package com.claimslearning.claimsapi.documents.entity;

import com.claimslearning.claimsapi.claims.entity.Claim;
import com.claimslearning.claimsapi.documents.storage.StoredDocument;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "claim_documents")
public class ClaimDocument {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;
    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;
    @Column(nullable = false, length = 64)
    private String sha256;
    @Column(name = "storage_key", nullable = false, unique = true, length = 100)
    private String storageKey;
    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    protected ClaimDocument() {}

    public ClaimDocument(UUID id, Claim claim, StoredDocument stored, Instant uploadedAt) {
        this.id = id;
        this.claim = claim;
        this.originalFilename = stored.originalFilename();
        this.contentType = stored.contentType();
        this.sizeBytes = stored.sizeBytes();
        this.sha256 = stored.sha256();
        this.storageKey = stored.storageKey();
        this.uploadedAt = uploadedAt;
    }

    public UUID getId() { return id; }
    public String getOriginalFilename() { return originalFilename; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getSha256() { return sha256; }
    public Instant getUploadedAt() { return uploadedAt; }
}
