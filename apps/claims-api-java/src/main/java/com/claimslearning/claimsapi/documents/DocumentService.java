package com.claimslearning.claimsapi.documents;

import com.claimslearning.claimsapi.claims.Claim;
import com.claimslearning.claimsapi.claims.ClaimService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {
    private final ClaimService claims;
    private final ClaimDocumentRepository documents;
    private final LocalDocumentStorage storage;

    public DocumentService(ClaimService claims, ClaimDocumentRepository documents,
                           LocalDocumentStorage storage) {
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
