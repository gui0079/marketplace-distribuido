package com.marketplace.backend.service;

import com.marketplace.backend.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar o diretório de uploads.", e);
        }
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Arquivo de imagem vazio.");
        }

        String contentType = file.getContentType();
        String originalName = file.getOriginalFilename();
        boolean validMime = contentType != null && ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase());
        boolean validExtension = originalName != null && originalName.toLowerCase().matches(".*\\.(jpg|jpeg|png|webp|gif)$");

        if (!validMime && !validExtension) {
            throw new BusinessException("Formato de imagem não suportado. Use JPG, PNG, WEBP ou GIF.");
        }

        String extension = extractExtension(originalName, contentType != null ? contentType : "image/jpeg");
        String filename = UUID.randomUUID() + extension;
        Path target = this.uploadRoot.resolve(filename).normalize();

        if (!target.startsWith(this.uploadRoot)) {
            throw new BusinessException("Nome de arquivo inválido.");
        }

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new BusinessException("Erro ao salvar a imagem no servidor.");
        }
    }

    public void deleteImage(String filePath) {
        if (filePath == null || !filePath.startsWith("/uploads/")) {
            return;
        }
        String filename = filePath.substring("/uploads/".length());
        Path target = this.uploadRoot.resolve(filename).normalize();
        if (target.startsWith(this.uploadRoot)) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
            }
        }
    }

    private String extractExtension(String originalName, String contentType) {
        if (originalName != null && originalName.contains(".")) {
            String ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
            if (ext.matches("\\.(jpg|jpeg|png|webp|gif)")) {
                return ext;
            }
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }
}
