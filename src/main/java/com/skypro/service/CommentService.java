package com.skypro.service;

import com.skypro.dto.comment.CommentDTO;
import com.skypro.dto.comment.CommentsDTO;
import com.skypro.dto.comment.CreateCommentDTO;
import com.skypro.exception.NotFoundException;
import com.skypro.mapper.CommentMapper;
import com.skypro.model.Ad;
import com.skypro.model.Comment;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.AdRepository;
import com.skypro.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для управления комментариями к объявлениям.
 * <p>
 * Предоставляет методы для создания, получения, обновления и удаления комментариев.
 * Все методы проверяют права доступа: только автор комментария или администратор
 * могут изменять или удалять комментарий.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final CommentMapper commentMapper;
    private final UserService userService;

    /**
     * Возвращает список всех комментариев к объявлению,
     * отсортированных по дате создания (от новых к старым).
     *
     * @param adId ID объявления
     * @return список комментариев
     * @throws NotFoundException если объявление не найдено
     */
    public CommentsDTO getComments(Long adId) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Ad not found"));

        List<Comment> comments = commentRepository.findByAdOrderByCreatedAtDesc(ad);
        List<CommentDTO> commentDTOs = comments.stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());

        return CommentsDTO.builder()
                .count(commentDTOs.size())
                .results(commentDTOs)
                .build();
    }

    /**
     * Создает новый комментарий к объявлению.
     *
     * @param adId              ID объявления
     * @param createCommentDTO  данные для создания комментария
     * @return ID созданного комментария
     * @throws NotFoundException если объявление не найдено
     */
    @Transactional
    public Long createComment(Long adId, CreateCommentDTO createCommentDTO) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Ad not found"));

        User author = userService.getCurrentUserEntity();

        Comment comment = commentMapper.toEntity(createCommentDTO);
        comment.setAuthor(author);
        comment.setAd(ad);

        Comment savedComment = commentRepository.save(comment);
        log.info("Comment created by: {} for ad: {}", author.getUsername(), adId);
        return savedComment.getId();
    }

    /**
     * Обновляет текст существующего комментария.
     * <p>
     * Проверяет, что текущий пользователь является автором комментария или администратором.
     * </p>
     *
     * @param adId               ID объявления
     * @param commentId          ID комментария
     * @param updateCommentDTO   новый текст комментария
     * @return обновлённый комментарий
     * @throws NotFoundException если комментарий не найден
     * @throws AccessDeniedException если пользователь не имеет прав на обновление
     */
    @Transactional
    public CommentDTO updateComment(Long adId, Long commentId, CreateCommentDTO updateCommentDTO) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));

        User currentUser = userService.getCurrentUserEntity();

        if (!comment.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to update comment {} without permission", currentUser.getUsername(), commentId);
            throw new AccessDeniedException("You don't have permission to update this comment");
        }

        commentMapper.updateCommentFromDto(updateCommentDTO, comment);
        Comment updatedComment = commentRepository.save(comment);
        log.info("Comment updated: {}", commentId);
        return commentMapper.toDto(updatedComment);
    }

    /**
     * Удаляет существующий комментарий.
     * <p>
     * Проверяет, что текущий пользователь является автором комментария или администратором.
     * </p>
     *
     * @param adId      ID объявления
     * @param commentId ID комментария
     * @throws NotFoundException если комментарий не найден
     * @throws AccessDeniedException если пользователь не имеет прав на удаление
     */
    @Transactional
    public void deleteComment(Long adId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));

        User currentUser = userService.getCurrentUserEntity();

        if (!comment.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to delete comment {} without permission", currentUser.getUsername(), commentId);
            throw new AccessDeniedException("You don't have permission to delete this comment");
        }

        commentRepository.delete(comment);
        log.info("Comment deleted: {}", commentId);
    }
}