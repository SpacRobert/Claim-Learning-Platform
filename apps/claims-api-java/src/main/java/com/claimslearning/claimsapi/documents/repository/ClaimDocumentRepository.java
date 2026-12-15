package com.claimslearning.claimsapi.documents.repository;
import com.claimslearning.claimsapi.documents.entity.ClaimDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, UUID> {
    List<ClaimDocument> findAllByClaim_IdOrderByUploadedAtAsc(UUID claimId);
    java.util.Optional<ClaimDocument> findByIdAndClaim_Id(UUID id, UUID claimId);
}
