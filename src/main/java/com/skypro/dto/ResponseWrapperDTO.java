package com.skypro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Обертка для ответа с ID")
public class ResponseWrapperDTO {

    @Schema(description = "ID созданной сущности", example = "1")
    private Long id;
}