package com.skypro.dto.ad;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Список объявлений")
public class AdsDTO {

    @Schema(description = "Общее количество объявлений", example = "10")
    private Integer count;

    @Builder.Default
    @Schema(description = "Список объявлений")
    private List<AdDTO> results = new ArrayList<>();
}