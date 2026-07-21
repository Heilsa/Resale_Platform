package com.skypro.service;

import com.skypro.dto.ad.*;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final ImageService imageService;
    private final UserService userService;

    public AdsDTO getAllAds() {
        List<Ad> ads = adRepository.findAll();
        List<AdDTO> adDTOs = ads.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());

        return AdsDTO.builder()
                .count(adDTOs.size())
                .results(adDTOs)
                .build();
    }

    public AdsDTO getMyAds() {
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

    public AdDetailsDTO getAdById(Long id) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ad not found"));
        return adMapper.toDetailsDto(ad);
    }

    @Transactional
    public Long createAd(CreateAdDTO createAdDTO, MultipartFile image) {
        User author = userService.getCurrentUserEntity();

        Ad ad = adMapper.toEntity(createAdDTO);
        ad.setAuthor(author);

        // Сохраняем изображение
        String imageUrl = imageService.saveImage(image, "ads");
        ad.setImageUrl(imageUrl);

        Ad savedAd = adRepository.save(ad);
        log.info("Ad created: {} by user: {}", savedAd.getTitle(), author.getUsername());
        return savedAd.getId();
    }

    @Transactional
    public AdDTO updateAd(Long id, UpdateAdDTO updateAdDTO) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        User currentUser = userService.getCurrentUserEntity();

        // Проверка прав: только автор или ADMIN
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

    @Transactional
    public void deleteAd(Long id) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        User currentUser = userService.getCurrentUserEntity();

        // Проверка прав: только автор или ADMIN
        if (!ad.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to delete ad {} without permission", currentUser.getUsername(), id);
            throw new AccessDeniedException("You don't have permission to delete this ad");
        }

        // Удаляем изображение
        if (ad.getImageUrl() != null) {
            imageService.deleteImage(ad.getImageUrl());
        }

        adRepository.delete(ad);
        log.info("Ad deleted: {}", id);
    }

    @Transactional
    public String updateAdImage(Long id, MultipartFile image) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        User currentUser = userService.getCurrentUserEntity();

        // Проверка прав: только автор или ADMIN
        if (!ad.getAuthor().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            log.warn("User {} tried to update image of ad {} without permission", currentUser.getUsername(), id);
            throw new AccessDeniedException("You don't have permission to update this ad image");
        }

        // Удаляем старое изображение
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