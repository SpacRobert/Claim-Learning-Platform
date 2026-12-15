package com.claimslearning.claimsapi.claims.exception;
import java.util.UUID;
public class ClaimNotFoundException extends RuntimeException {
    public ClaimNotFoundException(UUID id) { super("Claim " + id + " was not found"); }
}
