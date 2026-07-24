package com.skypro.service;

import com.skypro.dto.comment.CreateCommentDTO;
import com.skypro.dto.comment.CommentDTO;
import com.skypro.exception.NotFoundException;
import com.skypro.mapper.CommentMapper;
import com.skypro.model.Ad;
import com.skypro.model.Comment;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.AdRepository;
import com.skypro.repository.CommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private AdRepository adRepository;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private CommentService commentService;

    private User author;
    private Ad ad;
    private Comment comment;
    private CreateCommentDTO createCommentDTO;

    @BeforeEach
    void setUp() {
        author = User.builder()
                .id(1L)
                .username("author")
                .role(Role.USER)
                .build();

        ad = Ad.builder()
                .id(1L)
                .title("Test Ad")
                .author(author)
                .build();

        comment = Comment.builder()
                .id(1L)
                .text("Test comment")
                .author(author)
                .ad(ad)
                .build();

        createCommentDTO = CreateCommentDTO.builder()
                .text("New comment")
                .build();
    }

    @Test
    void createComment_shouldReturnCommentId() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(author);
        when(commentMapper.toEntity(createCommentDTO)).thenReturn(comment);
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        Long result = commentService.createComment(1L, createCommentDTO);

        assertNotNull(result);
        assertEquals(1L, result);
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void createComment_shouldThrowNotFoundException_whenAdNotFound() {
        when(adRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> commentService.createComment(999L, createCommentDTO));
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void updateComment_shouldReturnUpdatedComment() {
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(userService.getCurrentUserEntity()).thenReturn(author);
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);
        when(commentMapper.toDto(any(Comment.class))).thenReturn(CommentDTO.builder().id(1L).text("Updated comment").build());

        CommentDTO result = commentService.updateComment(1L, 1L, createCommentDTO);

        assertNotNull(result);
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void updateComment_shouldThrowNotFoundException_whenCommentNotFound() {
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> commentService.updateComment(1L, 999L, createCommentDTO));
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void deleteComment_shouldDeleteComment() {
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(userService.getCurrentUserEntity()).thenReturn(author);

        assertDoesNotThrow(() -> commentService.deleteComment(1L, 1L));
        verify(commentRepository).delete(any(Comment.class));
    }

    @Test
    void deleteComment_shouldThrowNotFoundException_whenCommentNotFound() {
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> commentService.deleteComment(1L, 999L));
        verify(commentRepository, never()).delete(any(Comment.class));
    }
}