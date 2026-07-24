package com.skypro.service;

import com.skypro.exception.ApiException;
import com.skypro.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Сервис для работы с изображениями.
 * <p>
 * Предоставляет методы для сохранения, удаления и получения изображений
 * в файловой системе. Изображения сохраняются в папку {@code uploads}
 * с уникальными именами.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@Service
public class ImageService {

    @Value("${app.upload.path:./uploads}")
    private String uploadPath;

    /**
     * Сохраняет изображение в файловой системе.
     * <p>
     * Генерирует уникальное имя файла с помощью {@link UUID},
     * сохраняет файл в указанную папку и возвращает URL для доступа к нему.
     * </p>
     *
     * @param file   файл изображения
     * @param folder папка для сохранения (avatars или ads)
     * @return URL сохранённого изображения
     * @throws ApiException если файл пустой (HTTP 400)
     * @throws ApiException если произошла ошибка ввода-вывода (HTTP 500)
     */
    public String saveImage(MultipartFile file, String folder) {
        try {
            if (file == null || file.isEmpty()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Image file is empty");
            }

            Path uploadDir = Paths.get(uploadPath, folder);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            Path filePath = uploadDir.resolve(filename);
            Files.write(filePath, file.getBytes());

            String imageUrl = "/" + folder + "/" + filename;
            log.info("Image saved: {}", imageUrl);
            return imageUrl;
        } catch (IOException e) {
            log.error("Failed to save image", e);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save image: " + e.getMessage());
        }
    }

    /**
     * Удаляет изображение из файловой системы.
     *
     * @param imageUrl URL изображения для удаления
     * @throws ApiException если произошла ошибка ввода-вывода (HTTP 500)
     */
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
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete image: " + e.getMessage());
        }
    }

    /**
     * Получает изображение из файловой системы в виде массива байтов.
     *
     * @param folder   папка с изображением
     * @param filename имя файла
     * @return массив байтов изображения
     * @throws NotFoundException если файл не найден
     * @throws ApiException если произошла ошибка ввода-вывода (HTTP 500)
     */
    public byte[] getImage(String folder, String filename) {
        try {
            Path filePath = Paths.get(uploadPath, folder, filename);
            if (!Files.exists(filePath)) {
                throw new NotFoundException("Image not found: " + filePath);
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("Failed to read image", e);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read image: " + e.getMessage());
        }
    }
}