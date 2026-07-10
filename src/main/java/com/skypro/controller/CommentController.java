package com.skypro.controller;

import com.skypro.dto.ResponseWrapperDTO;
import com.skypro.dto.comment.CommentDTO;
import com.skypro.dto.comment.CommentsDTO;
import com.skypro.dto.comment.CreateCommentDTO;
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

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/ads/{adId}/comments")
@Tag(name = "Комментарии", description = "API для управления комментариями")
@SecurityRequirement(name = "JWT")
public class CommentController {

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

        CommentDTO comment = CommentDTO.builder()
                .id(1L)
                .authorId(1L)
                .authorFirstName("John")
                .authorLastName("Doe")
                .authorAvatarUrl("/avatars/1.jpg")
                .text("Отличный товар!")
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(CommentsDTO.builder()
                .count(1)
                .results(List.of(comment))
                .build());
    }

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
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseWrapperDTO.builder().id(1L).build());
    }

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
        return ResponseEntity.noContent().build();
    }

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

        return ResponseEntity.ok(CommentDTO.builder()
                .id(commentId)
                .authorId(1L)
                .authorFirstName("John")
                .authorLastName("Doe")
                .authorAvatarUrl("/avatars/1.jpg")
                .text(updateCommentDTO.getText())
                .createdAt(LocalDateTime.now())
                .build());
    }
}