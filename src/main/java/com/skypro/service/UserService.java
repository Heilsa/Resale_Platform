package com.skypro.service;

import com.skypro.dto.user.NewPasswordDTO;
import com.skypro.dto.user.UpdateUserDTO;
import com.skypro.dto.user.UserDTO;
import com.skypro.exception.ApiException;
import com.skypro.exception.NotFoundException;
import com.skypro.mapper.UserMapper;
import com.skypro.model.User;
import com.skypro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Сервис для управления данными пользователя.
 * <p>
 * Предоставляет методы для получения, обновления профиля,
 * смены пароля и управления аватаром текущего авторизованного пользователя.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ImageService imageService;

    /**
     * Получает текущего авторизованного пользователя из контекста безопасности.
     *
     * @return сущность текущего пользователя
     * @throws NotFoundException если пользователь не найден
     */
    public User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    /**
     * Возвращает данные текущего авторизованного пользователя.
     *
     * @return DTO текущего пользователя
     */
    public UserDTO getCurrentUser() {
        User user = getCurrentUserEntity();
        return userMapper.toDto(user);
    }

    /**
     * Обновляет данные текущего авторизованного пользователя.
     *
     * @param updateUserDTO новые данные пользователя
     * @return обновлённый DTO пользователя
     */
    @Transactional
    public UserDTO updateUser(UpdateUserDTO updateUserDTO) {
        User user = getCurrentUserEntity();
        userMapper.updateUserFromDto(updateUserDTO, user);
        User updatedUser = userRepository.save(user);
        log.info("User updated: {}", updatedUser.getUsername());
        return userMapper.toDto(updatedUser);
    }

    /**
     * Изменяет пароль текущего авторизованного пользователя.
     * <p>
     * Проверяет, что текущий пароль введён верно, затем шифрует новый пароль и сохраняет его.
     * </p>
     *
     * @param newPasswordDTO старый и новый пароль
     * @throws ApiException если текущий пароль неверен (HTTP 400)
     */
    @Transactional
    public void changePassword(NewPasswordDTO newPasswordDTO) {
        User user = getCurrentUserEntity();

        if (!passwordEncoder.matches(newPasswordDTO.getCurrentPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPasswordDTO.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed for user: {}", user.getUsername());
    }

    /**
     * Загружает новый аватар для текущего пользователя.
     * <p>
     * Удаляет старый аватар (если есть), сохраняет новый и обновляет URL в профиле пользователя.
     * </p>
     *
     * @param avatar файл с изображением
     * @return URL сохранённого аватара
     */
    @Transactional
    public String updateAvatar(MultipartFile avatar) {
        User user = getCurrentUserEntity();

        if (user.getAvatarUrl() != null) {
            imageService.deleteImage(user.getAvatarUrl());
        }

        String avatarUrl = imageService.saveImage(avatar, "avatars");
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
        log.info("Avatar updated for user: {}", user.getUsername());
        return avatarUrl;
    }

    /**
     * Удаляет аватар текущего пользователя.
     */
    @Transactional
    public void deleteAvatar() {
        User user = getCurrentUserEntity();

        if (user.getAvatarUrl() != null) {
            imageService.deleteImage(user.getAvatarUrl());
            user.setAvatarUrl(null);
            userRepository.save(user);
            log.info("Avatar deleted for user: {}", user.getUsername());
        }
    }
}