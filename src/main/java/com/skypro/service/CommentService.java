package com.skypro.service;

import com.skypro.dto.comment.CommentDTO;
import com.skypro.dto.comment.CommentsDTO;
import com.skypro.dto.comment.CreateCommentDTO;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final CommentMapper commentMapper;
    private final UserService userService;

    public CommentsDTO getComments(Long adId) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        List<Comment> comments = commentRepository.findByAdOrderByCreatedAtDesc(ad);
        List<CommentDTO> commentDTOs = comments.stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());

        return CommentsDTO.builder()
                .count(commentDTOs.size())
                .results(commentDTOs)
                .build();
    }

    @Transactional
    public Long createComment(Long adId, CreateCommentDTO createCommentDTO) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        User author = userService.getCurrentUserEntity();

        Comment comment = commentMapper.toEntity(createCommentDTO);
        comment.setAuthor(author);
        comment.setAd(ad);

        Comment savedComment = commentRepository.save(comment);
        log.info("Comment created by: {} for ad: {}", author.getUsername(), adId);
        return savedComment.getId();
    }

    @Transactional
    public CommentDTO updateComment(Long adId, Long commentId, CreateCommentDTO updateCommentDTO) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User currentUser = userService.getCurrentUserEntity();

        // Проверка прав: только автор или ADMIN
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

    @Transactional
    public void deleteComment(Long adId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User currentUser = userService.getCurrentUserEntity();

        // Проверка прав: только автор или ADMIN
        if (!comment.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to delete comment {} without permission", currentUser.getUsername(), commentId);
            throw new AccessDeniedException("You don't have permission to delete this comment");
        }

        commentRepository.delete(comment);
        log.info("Comment deleted: {}", commentId);
    }
}