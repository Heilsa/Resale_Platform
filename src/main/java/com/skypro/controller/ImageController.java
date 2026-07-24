package com.skypro.controller;

import com.skypro.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для получения изображений.
 * <p>
 * Предоставляет REST API для доступа к сохранённым изображениям
 * (аватарам пользователей и картинкам объявлений).
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Изображения", description = "API для получения изображений")
public class ImageController {

    private final ImageService imageService;

    /**
     * Возвращает изображение по папке и имени файла.
     *
     * @param folder   папка (avatars или ads)
     * @param filename имя файла с расширением
     * @return массив байтов изображения
     */
    @Operation(
            summary = "Получение изображения",
            description = "Возвращает изображение по папке и имени файла"
    )
    @GetMapping(value = "/images/{folder}/{filename:.+}", produces = {
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_PNG_VALUE,
            MediaType.IMAGE_GIF_VALUE
    })
    public ResponseEntity<byte[]> getImage(
            @Parameter(description = "Папка (avatars или ads)", required = true)
            @PathVariable String folder,
            @Parameter(description = "Имя файла с расширением", required = true)
            @PathVariable String filename) {

        log.info("Getting image from folder: {}, filename: {}", folder, filename);
        byte[] image = imageService.getImage(folder, filename);

        MediaType mediaType = MediaType.IMAGE_JPEG;
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else if (lowerFilename.endsWith(".gif")) {
            mediaType = MediaType.IMAGE_GIF;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }
}