package com.claimslearning.claimsapi.documents.storage;
public record StoredDocument(String originalFilename, String contentType,
        long sizeBytes, String sha256, String storageKey) {}
