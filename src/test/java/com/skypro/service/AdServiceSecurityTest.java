package com.skypro.service;

import com.skypro.dto.ad.UpdateAdDTO;
import com.skypro.exception.NotFoundException;
import com.skypro.mapper.AdMapper;
import com.skypro.model.Ad;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.AdRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdServiceSecurityTest {

    @Mock
    private AdRepository adRepository;

    @Mock
    private UserService userService;

    @Mock
    private AdMapper adMapper;

    @Mock
    private ImageService imageService;

    @InjectMocks
    private AdService adService;

    private User author;
    private User otherUser;
    private User adminUser;
    private Ad ad;
    private UpdateAdDTO updateAdDTO;

    @BeforeEach
    void setUp() {
        author = User.builder()
                .id(1L)
                .username("author")
                .role(Role.USER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .username("other_user")
                .role(Role.USER)
                .build();

        adminUser = User.builder()
                .id(3L)
                .username("admin")
                .role(Role.ADMIN)
                .build();

        ad = Ad.builder()
                .id(1L)
                .title("Test Ad")
                .author(author)
                .build();

        updateAdDTO = UpdateAdDTO.builder()
                .title("Updated Ad")
                .description("Updated Description")
                .price(2000)
                .build();
    }

    // ========== ТЕСТЫ ДЛЯ updateAd ==========

    @Test
    void updateAd_shouldAllowAuthorToUpdate() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(author);
        when(adRepository.save(any(Ad.class))).thenReturn(ad);

        assertDoesNotThrow(() -> adService.updateAd(1L, updateAdDTO));

        verify(adRepository).save(any(Ad.class));
    }

    @Test
    void updateAd_shouldAllowAdminToUpdate() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(adminUser);
        when(adRepository.save(any(Ad.class))).thenReturn(ad);

        assertDoesNotThrow(() -> adService.updateAd(1L, updateAdDTO));

        verify(adRepository).save(any(Ad.class));
    }

    @Test
    void updateAd_shouldThrowAccessDeniedException_whenOtherUserTriesToUpdate() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(otherUser);

        assertThrows(AccessDeniedException.class,
                () -> adService.updateAd(1L, updateAdDTO));

        verify(adRepository, never()).save(any(Ad.class));
    }

    @Test
    void updateAd_shouldThrowNotFoundException_whenAdNotFound() {
        when(adRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> adService.updateAd(999L, updateAdDTO));

        verify(adRepository, never()).save(any(Ad.class));
    }

    // ========== ТЕСТЫ ДЛЯ deleteAd ==========

    @Test
    void deleteAd_shouldAllowAuthorToDelete() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(author);

        assertDoesNotThrow(() -> adService.deleteAd(1L));

        verify(adRepository).delete(any(Ad.class));
    }

    @Test
    void deleteAd_shouldAllowAdminToDelete() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(adminUser);

        assertDoesNotThrow(() -> adService.deleteAd(1L));

        verify(adRepository).delete(any(Ad.class));
    }

    @Test
    void deleteAd_shouldThrowAccessDeniedException_whenOtherUserTriesToDelete() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(otherUser);

        assertThrows(AccessDeniedException.class,
                () -> adService.deleteAd(1L));

        verify(adRepository, never()).delete(any(Ad.class));
    }

    @Test
    void deleteAd_shouldThrowNotFoundException_whenAdNotFound() {
        when(adRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> adService.deleteAd(999L));

        verify(adRepository, never()).delete(any(Ad.class));
    }

    // ========== ТЕСТЫ ДЛЯ updateAdImage ==========

    @Test
    void updateAdImage_shouldAllowAuthorToUpdateImage() {
        // Добавляем старую картинку, чтобы вызывался deleteImage
        ad.setImageUrl("/ads/old_image.jpg");

        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(author);
        when(imageService.saveImage(any(), anyString())).thenReturn("/ads/new_image.jpg");
        when(adRepository.save(any(Ad.class))).thenReturn(ad);

        assertDoesNotThrow(() -> adService.updateAdImage(1L, null));

        verify(adRepository).save(any(Ad.class));
        verify(imageService).deleteImage("/ads/old_image.jpg");
        verify(imageService).saveImage(any(), anyString());
    }

    @Test
    void updateAdImage_shouldAllowAdminToUpdateImage() {
        ad.setImageUrl("/ads/old_image.jpg");

        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(adminUser);
        when(imageService.saveImage(any(), anyString())).thenReturn("/ads/new_image.jpg");
        when(adRepository.save(any(Ad.class))).thenReturn(ad);

        assertDoesNotThrow(() -> adService.updateAdImage(1L, null));

        verify(adRepository).save(any(Ad.class));
    }

    @Test
    void updateAdImage_shouldThrowAccessDeniedException_whenOtherUserTriesToUpdateImage() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(otherUser);

        assertThrows(AccessDeniedException.class,
                () -> adService.updateAdImage(1L, null));

        verify(adRepository, never()).save(any(Ad.class));
    }
}