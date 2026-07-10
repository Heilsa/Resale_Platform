package com.skypro.controller;

import com.skypro.dto.ResponseWrapperDTO;
import com.skypro.dto.ad.AdDTO;
import com.skypro.dto.ad.AdDetailsDTO;
import com.skypro.dto.ad.AdsDTO;
import com.skypro.dto.ad.CreateAdDTO;
import com.skypro.dto.ad.UpdateAdDTO;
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

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
@Tag(name = "Объявления", description = "API для управления объявлениями")
@SecurityRequirement(name = "JWT")
public class AdController {

    private static final String DEFAULT_IMAGE_URL = "/ads/1/image";

    @Operation(
            summary = "Получение всех объявлений",
            description = "Возвращает список всех объявлений"
    )
    @ApiResponse(responseCode = "200", description = "Список объявлений")
    @GetMapping
    public ResponseEntity<AdsDTO> getAllAds() {
        log.info("Getting all ads");
        return ResponseEntity.ok(AdsDTO.builder()
                .count(1)
                .results(List.of(createDefaultAdDTO()))
                .build());
    }

    @Operation(
            summary = "Получение объявлений текущего пользователя",
            description = "Возвращает список объявлений текущего авторизованного пользователя"
    )
    @ApiResponse(responseCode = "200", description = "Список объявлений пользователя")
    @GetMapping("/me")
    public ResponseEntity<AdsDTO> getMyAds() {
        log.info("Getting current user ads");
        return ResponseEntity.ok(AdsDTO.builder()
                .count(1)
                .results(List.of(createDefaultAdDTO()))
                .build());
    }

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
        return ResponseEntity.ok(createDefaultAdDetailsDTO());
    }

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
            @Parameter(description = "Данные объявления", required = true)
            @RequestPart("properties") CreateAdDTO createAdDTO,
            @Parameter(description = "Изображение объявления", required = true)
            @RequestPart("image") MultipartFile image) {
        log.info("Creating ad: {}, image size: {}", createAdDTO, image.getSize());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseWrapperDTO.builder().id(1L).build());
    }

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
        log.info("Updating ad with id: {}, data: {}", id, updateAdDTO);
        return ResponseEntity.ok(AdDTO.builder()
                .id(id)
                .title(updateAdDTO.getTitle())
                .price(updateAdDTO.getPrice())
                .imageUrl(DEFAULT_IMAGE_URL)
                .build());
    }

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
        return ResponseEntity.noContent().build();
    }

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
        return ResponseEntity.ok(DEFAULT_IMAGE_URL);
    }

    private AdDTO createDefaultAdDTO() {
        return AdDTO.builder()
                .id(1L)
                .title("iPhone 15 Pro")
                .price(99999)
                .imageUrl(DEFAULT_IMAGE_URL)
                .build();
    }

    private AdDetailsDTO createDefaultAdDetailsDTO() {
        return AdDetailsDTO.builder()
                .id(1L)
                .title("iPhone 15 Pro")
                .description("Отличное состояние, полный комплект")
                .price(99999)
                .authorId(1L)
                .authorFirstName("John")
                .authorLastName("Doe")
                .authorEmail("john.doe@example.com")
                .imageUrl(DEFAULT_IMAGE_URL)
                .createdAt(LocalDateTime.now())
                .commentsCount(5)
                .build();
    }
}