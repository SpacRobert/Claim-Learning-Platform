package com.claimslearning.claimsapi.claims.repository;
import com.claimslearning.claimsapi.claims.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ClaimRepository extends JpaRepository<Claim, UUID> {}
