package com.claimslearning.claimsapi.documents;

import java.util.UUID;

public class DocumentNotFoundException extends RuntimeException {
    public DocumentNotFoundException(UUID id) {
        super("Document " + id + " was not found for this claim");
    }
}
