package com.skypro.dto.ad;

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
@Schema(description = "Детальная информация об объявлении")
public class AdDetailsDTO {

    @Schema(description = "ID объявления", example = "1")
    private Long id;

    @Schema(description = "Заголовок объявления", example = "iPhone 15 Pro")
    private String title;

    @Schema(description = "Описание объявления", example = "Отличное состояние, полный комплект")
    private String description;

    @Schema(description = "Цена объявления", example = "99999")
    private Integer price;

    @Schema(description = "ID автора", example = "5")
    private Long authorId;

    @Schema(description = "Имя автора", example = "John")
    private String authorFirstName;

    @Schema(description = "Фамилия автора", example = "Doe")
    private String authorLastName;

    @Schema(description = "Email автора", example = "john.doe@example.com")
    private String authorEmail;

    @Schema(description = "URL изображения", example = "/images/ads/123.jpg")
    private String imageUrl;

    @Schema(description = "Дата создания", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Количество комментариев", example = "5")
    private Integer commentsCount;
}