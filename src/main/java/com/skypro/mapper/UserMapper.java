package com.skypro.mapper;

import com.skypro.dto.user.UpdateUserDTO;
import com.skypro.dto.user.UserDTO;
import com.skypro.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Маппер для преобразования сущности {@link User} в DTO и обратно.
 * <p>
 * Использует библиотеку MapStruct для автоматической генерации кода маппинга.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {

    /**
     * Преобразует сущность пользователя в DTO.
     *
     * @param user сущность пользователя
     * @return DTO пользователя
     */
    UserDTO toDto(User user);

    /**
     * Обновляет существующую сущность пользователя из DTO.
     * <p>
     * Игнорирует поля, которые не должны обновляться: id, username, password, role, avatarUrl, createdAt, updatedAt, ads, comments, enabled.
     * </p>
     *
     * @param dto  DTO с новыми данными
     * @param user сущность для обновления
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "ads", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    void updateUserFromDto(UpdateUserDTO dto, @MappingTarget User user);
}