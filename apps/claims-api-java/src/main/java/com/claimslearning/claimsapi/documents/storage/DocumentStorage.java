package com.claimslearning.claimsapi.documents.storage;

import org.springframework.web.multipart.MultipartFile;

public interface DocumentStorage {
    StoredDocument store(MultipartFile file);
    void delete(String storageKey);
}
