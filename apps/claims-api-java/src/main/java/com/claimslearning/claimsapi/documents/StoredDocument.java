package com.claimslearning.claimsapi.documents;
public record StoredDocument(String originalFilename, String contentType,
        long sizeBytes, String sha256, String storageKey) {}
