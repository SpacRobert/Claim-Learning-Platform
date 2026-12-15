package com.claimslearning.claimsapi.documents.service.impl;

import com.claimslearning.claimsapi.claims.entity.Claim;
import com.claimslearning.claimsapi.claims.service.ClaimService;
import com.claimslearning.claimsapi.documents.dto.DocumentResponse;
import com.claimslearning.claimsapi.documents.entity.ClaimDocument;
import com.claimslearning.claimsapi.documents.exception.DocumentNotFoundException;
import com.claimslearning.claimsapi.documents.repository.ClaimDocumentRepository;
import com.claimslearning.claimsapi.documents.service.DocumentService;
import com.claimslearning.claimsapi.documents.storage.DocumentStorage;
import com.claimslearning.claimsapi.documents.storage.StoredDocument;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentServiceImpl implements DocumentService {
    private final ClaimService claims;
    private final ClaimDocumentRepository documents;
    private final DocumentStorage storage;

    public DocumentServiceImpl(ClaimService claims, ClaimDocumentRepository documents,
                           DocumentStorage storage) {
        this.claims = claims;
        this.documents = documents;
        this.storage = storage;
    }

    @Transactional
    public DocumentResponse upload(UUID claimId, MultipartFile file) {
        Claim claim = claims.requireClaim(claimId);
        StoredDocument stored = storage.store(file);
        try {
            ClaimDocument document = new ClaimDocument(UUID.randomUUID(), claim, stored, Instant.now());
            return DocumentResponse.from(documents.saveAndFlush(document));
        } catch (RuntimeException exception) {
            try { storage.delete(stored.storageKey()); }
            catch (RuntimeException cleanupException) { exception.addSuppressed(cleanupException); }
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public DocumentResponse find(UUID claimId, UUID documentId) {
        claims.requireClaim(claimId);
        return documents.findByIdAndClaim_Id(documentId, claimId)
                .map(DocumentResponse::from)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> list(UUID claimId) {
        claims.requireClaim(claimId);
        return documents.findAllByClaim_IdOrderByUploadedAtAsc(claimId).stream()
                .map(DocumentResponse::from).toList();
    }
}
