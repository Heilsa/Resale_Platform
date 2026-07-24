package com.skypro.mapper;

import com.skypro.dto.comment.CommentDTO;
import com.skypro.dto.comment.CreateCommentDTO;
import com.skypro.model.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Маппер для преобразования сущности {@link Comment} в DTO и обратно.
 * <p>
 * Использует библиотеку MapStruct для автоматической генерации кода маппинга.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Mapper(componentModel = "spring")
public interface CommentMapper {

    /**
     * Преобразует сущность комментария в DTO с информацией об авторе.
     *
     * @param comment сущность комментария
     * @return DTO комментария
     */
    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorLastName", source = "author.lastName")
    @Mapping(target = "authorAvatarUrl", source = "author.avatarUrl")
    @Mapping(target = "createdAt", source = "createdAt")
    CommentDTO toDto(Comment comment);

    /**
     * Преобразует DTO создания комментария в сущность.
     *
     * @param dto DTO создания комментария
     * @return сущность комментария
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "ad", ignore = true)
    Comment toEntity(CreateCommentDTO dto);

    /**
     * Обновляет существующую сущность комментария из DTO.
     *
     * @param dto     DTO с новыми данными
     * @param comment сущность для обновления
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "ad", ignore = true)
    void updateCommentFromDto(CreateCommentDTO dto, @MappingTarget Comment comment);
}