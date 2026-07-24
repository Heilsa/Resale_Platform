package com.skypro.service;

import com.skypro.dto.ad.CreateAdDTO;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdServiceTest {

    @Mock
    private AdRepository adRepository;

    @Mock
    private UserService userService;

    @Mock
    private AdMapper adMapper;

    @Mock
    private ImageService imageService;

    @Mock
    private MultipartFile imageFile;

    @InjectMocks
    private AdService adService;

    private User author;
    private Ad ad;
    private CreateAdDTO createAdDTO;
    private UpdateAdDTO updateAdDTO;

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
                .description("Test Description")
                .price(1000)
                .author(author)
                .build();

        createAdDTO = CreateAdDTO.builder()
                .title("New Ad")
                .description("Description")
                .price(1000)
                .build();

        updateAdDTO = UpdateAdDTO.builder()
                .title("Updated Ad")
                .description("Updated Description")
                .price(2000)
                .build();
    }

    @Test
    void createAd_shouldReturnAdId() {
        when(userService.getCurrentUserEntity()).thenReturn(author);
        when(adMapper.toEntity(createAdDTO)).thenReturn(ad);
        when(imageService.saveImage(any(MultipartFile.class), anyString())).thenReturn("/ads/image.jpg");
        when(adRepository.save(any(Ad.class))).thenReturn(ad);

        Long result = adService.createAd(createAdDTO, imageFile);

        assertNotNull(result);
        assertEquals(1L, result);
        verify(adRepository).save(any(Ad.class));
        verify(imageService).saveImage(any(MultipartFile.class), anyString());
    }

    @Test
    void getAdById_shouldReturnAdDetails() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));

        assertDoesNotThrow(() -> adService.getAdById(1L));
        verify(adRepository).findById(1L);
    }

    @Test
    void getAdById_shouldThrowNotFoundException_whenAdNotFound() {
        when(adRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> adService.getAdById(999L));
    }

    @Test
    void updateAd_shouldReturnUpdatedAd_whenAuthorUpdates() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(author);
        when(adRepository.save(any(Ad.class))).thenReturn(ad);

        assertDoesNotThrow(() -> adService.updateAd(1L, updateAdDTO));
        verify(adRepository).save(any(Ad.class));
    }

    @Test
    void deleteAd_shouldDeleteAd_whenAuthorDeletes() {
        when(adRepository.findById(1L)).thenReturn(Optional.of(ad));
        when(userService.getCurrentUserEntity()).thenReturn(author);

        assertDoesNotThrow(() -> adService.deleteAd(1L));
        verify(adRepository).delete(any(Ad.class));
    }
}