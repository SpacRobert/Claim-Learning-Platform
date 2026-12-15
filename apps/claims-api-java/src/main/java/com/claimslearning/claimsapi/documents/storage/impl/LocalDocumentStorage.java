package com.claimslearning.claimsapi.documents.storage.impl;

import com.claimslearning.claimsapi.documents.exception.InvalidDocumentException;
import com.claimslearning.claimsapi.documents.storage.DocumentStorage;
import com.claimslearning.claimsapi.documents.storage.StoredDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class LocalDocumentStorage implements DocumentStorage {
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            ".pdf", "application/pdf", ".jpg", "image/jpeg",
            ".jpeg", "image/jpeg", ".png", "image/png");
    private final Path root;

    public LocalDocumentStorage(@Value("${claims.documents.storage-path}") String storagePath) {
        this.root = Path.of(storagePath).toAbsolutePath().normalize();
    }

    public StoredDocument store(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new InvalidDocumentException("Choose a non-empty PDF, JPEG, or PNG file");
        if (file.getSize() > MAX_BYTES)
            throw new InvalidDocumentException("Document exceeds the 10 MB limit");

        String originalName = safeOriginalName(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        String expectedType = ALLOWED_TYPES.get(extension);
        String declaredType = file.getContentType();
        if (expectedType == null || declaredType == null
                || !expectedType.equalsIgnoreCase(declaredType))
            throw new InvalidDocumentException("Only PDF, JPEG, and PNG documents are accepted");

        try {
            byte[] header;
            try (InputStream input = file.getInputStream()) { header = input.readNBytes(8); }
            if (!matchesSignature(extension, header))
                throw new InvalidDocumentException("File content does not match its extension");

            Files.createDirectories(root);
            String key = UUID.randomUUID() + extension;
            Path destination = root.resolve(key).normalize();
            if (!destination.getParent().equals(root))
                throw new InvalidDocumentException("Invalid document name");

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream input = file.getInputStream();
                 DigestInputStream hashed = new DigestInputStream(input, digest)) {
                Files.copy(hashed, destination, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException exception) {
                Files.deleteIfExists(destination);
                throw exception;
            }
            return new StoredDocument(originalName, expectedType, file.getSize(),
                    HexFormat.of().formatHex(digest.digest()), key);
        } catch (InvalidDocumentException exception) {
            throw exception;
        } catch (IOException | NoSuchAlgorithmException exception) {
            throw new InvalidDocumentException("Could not store document", exception);
        }
    }

    public void delete(String storageKey) {
        try {
            Path file = root.resolve(storageKey).normalize();
            if (file.getParent().equals(root)) Files.deleteIfExists(file);
        } catch (IOException exception) {
            throw new InvalidDocumentException("Could not clean up stored document", exception);
        }
    }

    private static String safeOriginalName(String value) {
        if (value == null || value.isBlank())
            throw new InvalidDocumentException("Document filename is required");
        String normalized = value.replace('\\', '/');
        String name = normalized.substring(normalized.lastIndexOf('/') + 1).strip();
        if (name.isBlank()) throw new InvalidDocumentException("Document filename is required");
        return name.length() <= 255 ? name : name.substring(name.length() - 255);
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot).toLowerCase(Locale.ROOT);
    }

    private static boolean matchesSignature(String extension, byte[] header) {
        return switch (extension) {
            case ".pdf" -> startsWith(header, new byte[]{'%', 'P', 'D', 'F', '-'});
            case ".jpg", ".jpeg" -> startsWith(header,
                    new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
            case ".png" -> startsWith(header,
                    new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10});
            default -> false;
        };
    }

    private static boolean startsWith(byte[] input, byte[] signature) {
        if (input.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++)
            if (input[i] != signature[i]) return false;
        return true;
    }
}
