package com.claimslearning.claimsapi.documents.dto;

import com.claimslearning.claimsapi.documents.entity.ClaimDocument;
import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(UUID id, String originalFilename, String contentType,
        long sizeBytes, String sha256, Instant uploadedAt) {
    public static DocumentResponse from(ClaimDocument document) {
        return new DocumentResponse(document.getId(), document.getOriginalFilename(),
                document.getContentType(), document.getSizeBytes(), document.getSha256(),
                document.getUploadedAt());
    }
}
