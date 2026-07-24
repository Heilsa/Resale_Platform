package com.skypro.mapper;

import com.skypro.dto.ad.AdDTO;
import com.skypro.dto.ad.AdDetailsDTO;
import com.skypro.dto.ad.CreateAdDTO;
import com.skypro.dto.ad.UpdateAdDTO;
import com.skypro.model.Ad;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Маппер для преобразования сущности {@link Ad} в DTO и обратно.
 * <p>
 * Использует библиотеку MapStruct для автоматической генерации кода маппинга.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AdMapper {

    /**
     * Преобразует сущность объявления в краткий DTO.
     *
     * @param ad сущность объявления
     * @return краткий DTO объявления
     */
    @Mapping(target = "imageUrl", source = "imageUrl")
    AdDTO toDto(Ad ad);

    /**
     * Преобразует сущность объявления в детальный DTO с информацией об авторе и количеством комментариев.
     *
     * @param ad сущность объявления
     * @return детальный DTO объявления
     */
    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorLastName", source = "author.lastName")
    @Mapping(target = "authorEmail", source = "author.email")
    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "commentsCount", expression = "java(ad.getComments() != null ? ad.getComments().size() : 0)")
    AdDetailsDTO toDetailsDto(Ad ad);

    /**
     * Преобразует DTO создания объявления в сущность.
     *
     * @param dto DTO создания объявления
     * @return сущность объявления
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    Ad toEntity(CreateAdDTO dto);

    /**
     * Обновляет существующую сущность объявления из DTO.
     *
     * @param dto DTO с новыми данными
     * @param ad  сущность для обновления
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    void updateAdFromDto(UpdateAdDTO dto, @MappingTarget Ad ad);
}