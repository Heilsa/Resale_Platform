package com.skypro.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skypro.dto.ResponseWrapperDTO;
import com.skypro.dto.ad.*;
import com.skypro.service.AdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Контроллер для управления объявлениями.
 * <p>
 * Предоставляет REST API для создания, получения, обновления и удаления объявлений,
 * а также для работы с изображениями объявлений.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
@Tag(name = "Объявления", description = "API для управления объявлениями")
@SecurityRequirement(name = "JWT")
public class AdController {

    private final AdService adService;
    private final ObjectMapper objectMapper;

    /**
     * Возвращает список всех объявлений.
     *
     * @return список объявлений
     */
    @Operation(
            summary = "Получение всех объявлений",
            description = "Возвращает список всех объявлений"
    )
    @ApiResponse(responseCode = "200", description = "Список объявлений")
    @GetMapping
    public ResponseEntity<AdsDTO> getAllAds() {
        log.info("Getting all ads");
        return ResponseEntity.ok(adService.getAllAds());
    }

    /**
     * Возвращает список объявлений текущего авторизованного пользователя.
     *
     * @return список объявлений пользователя
     */
    @Operation(
            summary = "Получение объявлений текущего пользователя",
            description = "Возвращает список объявлений текущего авторизованного пользователя"
    )
    @ApiResponse(responseCode = "200", description = "Список объявлений пользователя")
    @GetMapping("/me")
    public ResponseEntity<AdsDTO> getMyAds() {
        log.info("Getting current user ads");
        return ResponseEntity.ok(adService.getMyAds());
    }

    /**
     * Возвращает детальную информацию об объявлении по ID.
     *
     * @param id ID объявления
     * @return детальная информация об объявлении
     */
    @Operation(
            summary = "Получение объявления по ID",
            description = "Возвращает детальную информацию об объявлении"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Объявление найдено"),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<AdDetailsDTO> getAdById(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long id) {
        log.info("Getting ad by id: {}", id);
        return ResponseEntity.ok(adService.getAdById(id));
    }

    /**
     * Создает новое объявление с изображением.
     *
     * @param propertiesJson JSON с данными объявления
     * @param image          файл с изображением
     * @return ID созданного объявления
     */
    @Operation(
            summary = "Создание объявления",
            description = "Создает новое объявление с изображением"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Объявление создано"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseWrapperDTO> createAd(
            @Parameter(description = "Данные объявления (JSON)", required = true)
            @RequestParam("properties") String propertiesJson,
            @Parameter(description = "Изображение объявления", required = true)
            @RequestParam("image") MultipartFile image) {

        log.info("=== CREATE AD CONTROLLER CALLED ===");
        log.info("Properties JSON: {}", propertiesJson);
        log.info("Image name: {}, size: {} bytes", image.getOriginalFilename(), image.getSize());

        try {
            CreateAdDTO createAdDTO = objectMapper.readValue(propertiesJson, CreateAdDTO.class);
            log.info("Parsed DTO: {}", createAdDTO);

            Long adId = adService.createAd(createAdDTO, image);
            log.info("Ad created with ID: {}", adId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseWrapperDTO.builder().id(adId).build());
        } catch (Exception e) {
            log.error("Failed to parse properties JSON", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Обновляет данные существующего объявления.
     *
     * @param id           ID объявления
     * @param updateAdDTO  новые данные объявления
     * @return обновлённое объявление
     */
    @Operation(
            summary = "Обновление объявления",
            description = "Обновляет данные существующего объявления"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Объявление обновлено"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Нет прав на обновление",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/{id}")
    public ResponseEntity<AdDTO> updateAd(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UpdateAdDTO updateAdDTO) {
        log.info("Updating ad with id: {}", id);
        return ResponseEntity.ok(adService.updateAd(id, updateAdDTO));
    }

    /**
     * Удаляет существующее объявление.
     *
     * @param id ID объявления
     * @return статус 204 No Content
     */
    @Operation(
            summary = "Удаление объявления",
            description = "Удаляет существующее объявление"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Объявление удалено"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Нет прав на удаление",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAd(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long id) {
        log.info("Deleting ad with id: {}", id);
        adService.deleteAd(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Обновляет изображение существующего объявления.
     *
     * @param id    ID объявления
     * @param image новый файл изображения
     * @return URL нового изображения
     */
    @Operation(
            summary = "Обновление изображения объявления",
            description = "Обновляет изображение существующего объявления"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Изображение обновлено"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Нет прав на обновление",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> updateAdImage(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long id,
            @Parameter(description = "Новое изображение", required = true)
            @RequestParam("image") MultipartFile image) {
        log.info("Updating image for ad: {}, file size: {}", id, image.getSize());
        String imageUrl = adService.updateAdImage(id, image);
        return ResponseEntity.ok(imageUrl);
    }
}