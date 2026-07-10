package com.skypro.dto.ad;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на обновление объявления")
public class UpdateAdDTO {

    @NotBlank(message = "Заголовок не может быть пустым")
    @Size(min = 4, max = 100, message = "Заголовок должен содержать от 4 до 100 символов")
    @Schema(description = "Заголовок объявления", example = "iPhone 15 Pro", required = true)
    private String title;

    @NotBlank(message = "Описание не может быть пустым")
    @Size(min = 10, max = 2000, message = "Описание должно содержать от 10 до 2000 символов")
    @Schema(description = "Описание объявления", example = "Отличное состояние, полный комплект", required = true)
    private String description;

    @NotNull(message = "Цена не может быть пустой")
    @Positive(message = "Цена должна быть положительным числом")
    @Schema(description = "Цена объявления", example = "99999", required = true)
    private Integer price;
}