package com.claimslearning.claimsapi.documents.controller;

import com.claimslearning.claimsapi.documents.dto.DocumentResponse;
import com.claimslearning.claimsapi.documents.service.DocumentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/claims/{claimId}/documents")
public class DocumentController {
    private final DocumentService documents;
    public DocumentController(DocumentService documents) { this.documents = documents; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> upload(
            @PathVariable UUID claimId, @RequestParam("file") MultipartFile file) {
        DocumentResponse response = documents.upload(claimId, file);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{documentId}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{documentId}")
    public DocumentResponse find(@PathVariable UUID claimId, @PathVariable UUID documentId) {
        return documents.find(claimId, documentId);
    }

    @GetMapping
    public List<DocumentResponse> list(@PathVariable UUID claimId) {
        return documents.list(claimId);
    }
}
