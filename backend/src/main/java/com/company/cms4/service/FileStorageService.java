package com.company.cms4.service;

import com.company.cms4.repository.AttachmentRepository;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class FileStorageService {
    private final Map<String, StoredObject> objects = new ConcurrentHashMap<>();

    @PostConstruct
    void seed() {
        objects.put(
            AttachmentRepository.STORAGE_SECURITY,
            new StoredObject(AttachmentRepository.STORAGE_SECURITY, "security-awareness.pdf", "application/pdf", "Seed security awareness PDF".getBytes(StandardCharsets.UTF_8), "seed-checksum")
        );
    }

    public StoredObject store(String filename, String mimeType, byte[] bytes) {
        String id = "storage-" + UUID.randomUUID();
        var stored = new StoredObject(id, filename, mimeType, bytes.clone(), checksum(bytes));
        objects.put(id, stored);
        return stored;
    }

    public StoredObject get(String id) {
        return objects.getOrDefault(id, new StoredObject(id, "missing.txt", "text/plain", "File storage object is unavailable.".getBytes(StandardCharsets.UTF_8), "missing"));
    }

    private String checksum(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException ex) {
            return UUID.randomUUID().toString();
        }
    }

    public record StoredObject(String id, String filename, String mimeType, byte[] bytes, String checksum) {
    }
}
