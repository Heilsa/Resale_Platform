package com.skypro.service;

import com.skypro.dto.user.UpdateUserDTO;
import com.skypro.dto.user.UserDTO;
import com.skypro.exception.NotFoundException;
import com.skypro.mapper.UserMapper;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ImageService imageService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserDTO userDTO;
    private UpdateUserDTO updateUserDTO;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("test_user")
                .password("encoded_password")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .phone("+7 (999) 111-22-33")
                .role(Role.USER)
                .enabled(true)
                .build();

        userDTO = UserDTO.builder()
                .id(1L)
                .username("test_user")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .phone("+7 (999) 111-22-33")
                .role("USER")
                .build();

        updateUserDTO = UpdateUserDTO.builder()
                .firstName("Updated")
                .lastName("User")
                .email("updated@example.com")
                .phone("+7 (999) 222-33-44")
                .build();
    }

    @Test
    void getCurrentUserEntity_shouldReturnUser_whenUserExists() {
        when(authentication.getName()).thenReturn("test_user");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByUsername("test_user")).thenReturn(Optional.of(user));

        User result = userService.getCurrentUserEntity();

        assertNotNull(result);
        assertEquals(user.getUsername(), result.getUsername());
    }

    @Test
    void getCurrentUserEntity_shouldThrowNotFoundException_whenUserNotFound() {
        when(authentication.getName()).thenReturn("unknown_user");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByUsername("unknown_user")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> userService.getCurrentUserEntity());
    }

    @Test
    void getCurrentUser_shouldReturnUserDTO() {
        when(authentication.getName()).thenReturn("test_user");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByUsername("test_user")).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDTO);

        UserDTO result = userService.getCurrentUser();

        assertNotNull(result);
        assertEquals(userDTO.getUsername(), result.getUsername());
    }

    @Test
    void updateUser_shouldReturnUpdatedUserDTO() {
        when(authentication.getName()).thenReturn("test_user");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByUsername("test_user")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toDto(any(User.class))).thenReturn(userDTO);

        UserDTO result = userService.updateUser(updateUserDTO);

        assertNotNull(result);
        verify(userMapper).updateUserFromDto(updateUserDTO, user);
        verify(userRepository).save(user);
    }
}