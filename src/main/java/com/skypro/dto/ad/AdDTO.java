package com.skypro.dto.ad;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Объявление (краткая информация)")
public class AdDTO {

    @Schema(description = "ID объявления", example = "1")
    private Long id;

    @Schema(description = "Заголовок объявления", example = "iPhone 15 Pro")
    private String title;

    @Schema(description = "Цена объявления", example = "99999")
    private Integer price;

    @Schema(description = "URL изображения", example = "/images/ads/123.jpg")
    private String imageUrl;
}