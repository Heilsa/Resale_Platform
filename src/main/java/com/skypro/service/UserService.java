package com.skypro.service;

import com.skypro.dto.user.NewPasswordDTO;
import com.skypro.dto.user.UpdateUserDTO;
import com.skypro.dto.user.UserDTO;
import com.skypro.mapper.UserMapper;
import com.skypro.model.User;
import com.skypro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ImageService imageService;

    public User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserDTO getCurrentUser() {
        User user = getCurrentUserEntity();
        return userMapper.toDto(user);
    }

    @Transactional
    public UserDTO updateUser(UpdateUserDTO updateUserDTO) {
        User user = getCurrentUserEntity();
        userMapper.updateUserFromDto(updateUserDTO, user);
        User updatedUser = userRepository.save(user);
        log.info("User updated: {}", updatedUser.getUsername());
        return userMapper.toDto(updatedUser);
    }

    @Transactional
    public void changePassword(NewPasswordDTO newPasswordDTO) {
        User user = getCurrentUserEntity();

        if (!passwordEncoder.matches(newPasswordDTO.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPasswordDTO.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed for user: {}", user.getUsername());
    }

    @Transactional
    public String updateAvatar(MultipartFile avatar) {
        User user = getCurrentUserEntity();

        // Удаляем старый аватар
        if (user.getAvatarUrl() != null) {
            imageService.deleteImage(user.getAvatarUrl());
        }

        String avatarUrl = imageService.saveImage(avatar, "avatars");
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
        log.info("Avatar updated for user: {}", user.getUsername());
        return avatarUrl;
    }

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