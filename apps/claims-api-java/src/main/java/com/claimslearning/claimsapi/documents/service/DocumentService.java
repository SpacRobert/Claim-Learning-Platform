package com.claimslearning.claimsapi.documents.service;

import com.claimslearning.claimsapi.documents.dto.DocumentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface DocumentService {
    DocumentResponse upload(UUID claimId, MultipartFile file);
    DocumentResponse find(UUID claimId, UUID documentId);
    List<DocumentResponse> list(UUID claimId);
}
