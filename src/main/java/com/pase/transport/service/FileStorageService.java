package com.pase.transport.service;

import com.pase.transport.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new BusinessException("Unable to initialize upload directory");
        }
    }

    public String storePdf(MultipartFile file) {
        validateNotEmpty(file);
        String name = safeName(file.getOriginalFilename()).toLowerCase(Locale.ROOT);
        boolean isPdf = "application/pdf".equalsIgnoreCase(file.getContentType()) || name.endsWith(".pdf");
        if (!isPdf) {
            throw new BusinessException("Only PDF files are accepted");
        }
        return saveWithExtension(file, ".pdf");
    }

    public String storeImage(MultipartFile file) {
        validateNotEmpty(file);
        String name = safeName(file.getOriginalFilename()).toLowerCase(Locale.ROOT);
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase(Locale.ROOT) : "";

        String ext;
        if ("image/png".equals(contentType) || name.endsWith(".png")) {
            ext = ".png";
        } else if ("image/jpeg".equals(contentType) || name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            ext = ".jpg";
        } else {
            throw new BusinessException("Only PNG and JPG images are accepted");
        }
        return saveWithExtension(file, ext);
    }

    private void validateNotEmpty(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Uploaded file cannot be empty");
        }
    }

    private String safeName(String original) {
        return original == null ? "" : Paths.get(original).getFileName().toString();
    }

    private String saveWithExtension(MultipartFile file, String ext) {
        try {
            Files.createDirectories(this.uploadRoot);
            String fileName = UUID.randomUUID() + ext;
            Path destination = this.uploadRoot.resolve(fileName).normalize();
            if (!destination.startsWith(this.uploadRoot)) {
                throw new BusinessException("Invalid file path");
            }
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            log.info("Saved file {}", fileName);
            return fileName;
        } catch (IOException ex) {
            throw new BusinessException("Error saving uploaded file");
        }
    }
}
