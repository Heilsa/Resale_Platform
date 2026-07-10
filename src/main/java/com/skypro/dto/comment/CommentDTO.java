package com.skypro.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Комментарий")
public class CommentDTO {

    @Schema(description = "ID комментария", example = "1")
    private Long id;

    @Schema(description = "ID автора", example = "5")
    private Long authorId;

    @Schema(description = "Имя автора", example = "John")
    private String authorFirstName;

    @Schema(description = "Фамилия автора", example = "Doe")
    private String authorLastName;

    @Schema(description = "URL аватара автора", example = "/avatars/123.jpg")
    private String authorAvatarUrl;

    @Schema(description = "Текст комментария", example = "Отличный товар!")
    private String text;

    @Schema(description = "Дата создания", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;
}