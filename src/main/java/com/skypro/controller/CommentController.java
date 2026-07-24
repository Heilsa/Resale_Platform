package com.skypro.controller;

import com.skypro.dto.ResponseWrapperDTO;
import com.skypro.dto.comment.CommentDTO;
import com.skypro.dto.comment.CommentsDTO;
import com.skypro.dto.comment.CreateCommentDTO;
import com.skypro.service.CommentService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для управления комментариями к объявлениям.
 * <p>
 * Предоставляет REST API для создания, получения, обновления и удаления комментариев.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/ads/{adId}/comments")
@Tag(name = "Комментарии", description = "API для управления комментариями")
@SecurityRequirement(name = "JWT")
public class CommentController {

    private final CommentService commentService;

    /**
     * Возвращает список всех комментариев к объявлению.
     *
     * @param adId ID объявления
     * @return список комментариев
     */
    @Operation(
            summary = "Получение всех комментариев к объявлению",
            description = "Возвращает список всех комментариев для указанного объявления"
    )
    @ApiResponse(responseCode = "200", description = "Список комментариев")
    @GetMapping
    public ResponseEntity<CommentsDTO> getComments(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long adId) {
        log.info("Getting comments for ad: {}", adId);
        return ResponseEntity.ok(commentService.getComments(adId));
    }

    /**
     * Создает новый комментарий к объявлению.
     *
     * @param adId              ID объявления
     * @param createCommentDTO  текст комментария
     * @return ID созданного комментария
     */
    @Operation(
            summary = "Создание комментария к объявлению",
            description = "Создает новый комментарий для указанного объявления"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Комментарий создан"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Объявление не найдено",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping
    public ResponseEntity<ResponseWrapperDTO> createComment(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long adId,
            @Valid @RequestBody CreateCommentDTO createCommentDTO) {
        log.info("Creating comment for ad: {}, text: {}", adId, createCommentDTO.getText());
        Long commentId = commentService.createComment(adId, createCommentDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseWrapperDTO.builder().id(commentId).build());
    }

    /**
     * Удаляет существующий комментарий.
     *
     * @param adId      ID объявления
     * @param commentId ID комментария
     * @return статус 204 No Content
     */
    @Operation(
            summary = "Удаление комментария",
            description = "Удаляет существующий комментарий"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Комментарий удален"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Нет прав на удаление",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Комментарий не найден",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long adId,
            @Parameter(description = "ID комментария", required = true)
            @PathVariable Long commentId) {
        log.info("Deleting comment: {} from ad: {}", commentId, adId);
        commentService.deleteComment(adId, commentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Обновляет текст существующего комментария.
     *
     * @param adId               ID объявления
     * @param commentId          ID комментария
     * @param updateCommentDTO   новый текст комментария
     * @return обновлённый комментарий
     */
    @Operation(
            summary = "Обновление комментария",
            description = "Обновляет текст существующего комментария"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Комментарий обновлен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Нет прав на обновление",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "404", description = "Комментарий не найден",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/{commentId}")
    public ResponseEntity<CommentDTO> updateComment(
            @Parameter(description = "ID объявления", required = true)
            @PathVariable Long adId,
            @Parameter(description = "ID комментария", required = true)
            @PathVariable Long commentId,
            @Valid @RequestBody CreateCommentDTO updateCommentDTO) {
        log.info("Updating comment: {} from ad: {}, text: {}",
                commentId, adId, updateCommentDTO.getText());
        return ResponseEntity.ok(commentService.updateComment(adId, commentId, updateCommentDTO));
    }
}