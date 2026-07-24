package com.skypro.service;

import com.skypro.dto.ad.*;
import com.skypro.exception.NotFoundException;
import com.skypro.mapper.AdMapper;
import com.skypro.model.Ad;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.AdRepository;
import com.skypro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для управления объявлениями.
 * <p>
 * Предоставляет методы для создания, получения, обновления и удаления объявлений,
 * а также для работы с изображениями объявлений.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final ImageService imageService;
    private final UserService userService;

    /**
     * Возвращает список всех объявлений.
     *
     * @return список объявлений в формате DTO
     */
    public AdsDTO getAllAds() {
        log.info("=== AdService.getAllAds() called ===");
        List<Ad> ads = adRepository.findAll();
        List<AdDTO> adDTOs = ads.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());

        return AdsDTO.builder()
                .count(adDTOs.size())
                .results(adDTOs)
                .build();
    }

    /**
     * Возвращает список объявлений текущего авторизованного пользователя.
     *
     * @return список объявлений пользователя
     */
    public AdsDTO getMyAds() {
        log.info("=== AdService.getMyAds() called ===");
        User user = userService.getCurrentUserEntity();
        List<Ad> ads = adRepository.findByAuthor(user);
        List<AdDTO> adDTOs = ads.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());

        return AdsDTO.builder()
                .count(adDTOs.size())
                .results(adDTOs)
                .build();
    }

    /**
     * Возвращает детальную информацию об объявлении по ID.
     *
     * @param id ID объявления
     * @return детальная информация об объявлении
     * @throws NotFoundException если объявление не найдено
     */
    public AdDetailsDTO getAdById(Long id) {
        log.info("=== AdService.getAdById() called for id: {} ===", id);
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ad not found"));
        return adMapper.toDetailsDto(ad);
    }

    /**
     * Создает новое объявление.
     * <p>
     * Автор объявления определяется из текущего контекста безопасности.
     * Изображение сохраняется в файловой системе.
     * </p>
     *
     * @param createAdDTO данные для создания объявления
     * @param image       файл с изображением
     * @return ID созданного объявления
     */
    @Transactional
    public Long createAd(CreateAdDTO createAdDTO, MultipartFile image) {
        log.info("=== AD SERVICE CREATE AD CALLED ===");
        log.info("DTO: {}", createAdDTO);

        User author = userService.getCurrentUserEntity();
        log.info("Author: {}", author.getUsername());

        Ad ad = adMapper.toEntity(createAdDTO);
        ad.setAuthor(author);
        log.info("Ad entity created, author set");

        String imageUrl = imageService.saveImage(image, "ads");
        log.info("Image saved, URL: {}", imageUrl);
        ad.setImageUrl(imageUrl);

        Ad savedAd = adRepository.save(ad);
        log.info("Ad saved successfully with ID: {}", savedAd.getId());

        return savedAd.getId();
    }

    /**
     * Обновляет данные существующего объявления.
     * <p>
     * Проверяет, что текущий пользователь является автором объявления или администратором.
     * </p>
     *
     * @param id            ID объявления
     * @param updateAdDTO   новые данные объявления
     * @return обновлённое объявление
     * @throws NotFoundException если объявление не найдено
     * @throws AccessDeniedException если пользователь не имеет прав на обновление
     */
    @Transactional
    public AdDTO updateAd(Long id, UpdateAdDTO updateAdDTO) {
        log.info("=== AdService.updateAd() called for id: {} ===", id);

        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ad not found"));

        User currentUser = userService.getCurrentUserEntity();
        log.info("Current user: {}", currentUser.getUsername());

        if (!ad.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to update ad {} without permission", currentUser.getUsername(), id);
            throw new AccessDeniedException("You don't have permission to update this ad");
        }

        adMapper.updateAdFromDto(updateAdDTO, ad);
        Ad updatedAd = adRepository.save(ad);
        log.info("Ad updated: {}", updatedAd.getTitle());
        return adMapper.toDto(updatedAd);
    }

    /**
     * Удаляет существующее объявление.
     * <p>
     * Проверяет, что текущий пользователь является автором объявления или администратором.
     * Удаляет связанное изображение из файловой системы.
     * </p>
     *
     * @param id ID объявления
     * @throws NotFoundException если объявление не найдено
     * @throws AccessDeniedException если пользователь не имеет прав на удаление
     */
    @Transactional
    public void deleteAd(Long id) {
        log.info("=== AdService.deleteAd() called for id: {} ===", id);

        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ad not found"));

        User currentUser = userService.getCurrentUserEntity();
        log.info("Current user: {}", currentUser.getUsername());

        if (!ad.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to delete ad {} without permission", currentUser.getUsername(), id);
            throw new AccessDeniedException("You don't have permission to delete this ad");
        }

        if (ad.getImageUrl() != null) {
            imageService.deleteImage(ad.getImageUrl());
        }

        adRepository.delete(ad);
        log.info("Ad deleted: {}", id);
    }

    /**
     * Обновляет изображение существующего объявления.
     * <p>
     * Проверяет, что текущий пользователь является автором объявления или администратором.
     * Удаляет старое изображение и сохраняет новое.
     * </p>
     *
     * @param id    ID объявления
     * @param image новый файл изображения
     * @return URL нового изображения
     * @throws NotFoundException если объявление не найдено
     * @throws AccessDeniedException если пользователь не имеет прав на обновление
     */
    @Transactional
    public String updateAdImage(Long id, MultipartFile image) {
        log.info("=== AdService.updateAdImage() called for id: {} ===", id);

        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ad not found"));

        User currentUser = userService.getCurrentUserEntity();
        log.info("Current user: {}", currentUser.getUsername());

        if (!ad.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to update image of ad {} without permission", currentUser.getUsername(), id);
            throw new AccessDeniedException("You don't have permission to update this ad image");
        }

        if (ad.getImageUrl() != null) {
            imageService.deleteImage(ad.getImageUrl());
        }

        String imageUrl = imageService.saveImage(image, "ads");
        ad.setImageUrl(imageUrl);
        adRepository.save(ad);
        log.info("Image updated for ad: {}", id);
        return imageUrl;
    }
}