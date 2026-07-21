package com.skypro.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
public class ImageService {

    @Value("${app.upload.path:./uploads}")
    private String uploadPath;

    public String saveImage(MultipartFile file, String folder) {
        try {
            if (file == null || file.isEmpty()) {
                throw new RuntimeException("Image file is empty");
            }

            // Создаем директорию, если её нет
            Path uploadDir = Paths.get(uploadPath, folder);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Генерируем уникальное имя файла
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // Сохраняем файл
            Path filePath = uploadDir.resolve(filename);
            Files.write(filePath, file.getBytes());

            String imageUrl = "/" + folder + "/" + filename;
            log.info("Image saved: {}", imageUrl);
            return imageUrl;
        } catch (IOException e) {
            log.error("Failed to save image", e);
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }

    public void deleteImage(String imageUrl) {
        try {
            if (imageUrl == null || imageUrl.isEmpty()) {
                return;
            }

            String path = imageUrl.substring(1);
            Path filePath = Paths.get(uploadPath, path);

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("Image deleted: {}", imageUrl);
            }
        } catch (IOException e) {
            log.error("Failed to delete image", e);
            throw new RuntimeException("Failed to delete image: " + e.getMessage());
        }
    }

    public byte[] getImage(String folder, String filename) {
        try {
            Path filePath = Paths.get(uploadPath, folder, filename);
            if (!Files.exists(filePath)) {
                throw new RuntimeException("Image not found: " + filePath);
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("Failed to read image", e);
            throw new RuntimeException("Failed to read image: " + e.getMessage());
        }
    }
}