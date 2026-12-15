package com.claimslearning.claimsapi.claims;
import java.util.UUID;
public class ClaimNotFoundException extends RuntimeException {
    public ClaimNotFoundException(UUID id) { super("Claim " + id + " was not found"); }
}
