package com.club.material.catalog.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageService {

    private final Path uploadDirPath;
    private final String publicBaseUrl;
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_BYTES = 5L * 1024 * 1024; // 5MB

    public ImageStorageService(
        @Value("${app.upload.dir:uploads}") String uploadDir,
        @Value("${app.upload.base-url:/uploads}") String publicBaseUrl
    ) throws IOException {
        this.uploadDirPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length()-1) : publicBaseUrl;
        Files.createDirectories(this.uploadDirPath);
    }

    public String save(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IOException("empty file");
        if (file.getSize() > MAX_BYTES) throw new IOException("file too large");
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED.contains(contentType)) {
            throw new IOException("unsupported content type");
        }
        String ext = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png"  -> ".png";
            case "image/webp" -> ".webp";
            default -> "";
        };
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = uploadDirPath.resolve(filename).normalize();
        file.transferTo(target.toFile());
        return publicBaseUrl + "/" + filename; // ex: /uploads/xxxx.jpg
    }
}
