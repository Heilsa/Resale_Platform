package com.skypro.service;

import com.skypro.dto.auth.LoginDTO;
import com.skypro.dto.auth.RegisterDTO;
import com.skypro.exception.ApiException;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.UserRepository;
import com.skypro.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private RegisterDTO registerDTO;
    private LoginDTO loginDTO;
    private User user;

    @BeforeEach
    void setUp() {
        registerDTO = RegisterDTO.builder()
                .username("test_user")
                .password("password123")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .phone("+7 (999) 111-22-33")
                .build();

        loginDTO = LoginDTO.builder()
                .username("test_user")
                .password("password123")
                .build();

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
    }

    @Test
    void register_shouldCreateUser_whenValidData() {
        when(userRepository.existsByUsername(registerDTO.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registerDTO.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registerDTO.getPassword())).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(user);

        authService.register(registerDTO);

        verify(userRepository).save(any(User.class));
        verify(userRepository).existsByUsername(registerDTO.getUsername());
        verify(userRepository).existsByEmail(registerDTO.getEmail());
    }

    @Test
    void register_shouldThrowConflictException_whenUsernameExists() {
        when(userRepository.existsByUsername(registerDTO.getUsername())).thenReturn(true);

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(registerDTO));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("Username already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_shouldThrowConflictException_whenEmailExists() {
        when(userRepository.existsByUsername(registerDTO.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registerDTO.getEmail())).thenReturn(true);

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(registerDTO));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_shouldReturnToken_whenValidCredentials() {
        String expectedToken = "jwt_token";
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn(expectedToken);

        String token = authService.login(loginDTO);

        assertEquals(expectedToken, token);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtTokenProvider).generateToken(authentication);
    }

    @Test
    void login_shouldThrowBadCredentialsException_whenInvalidCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(loginDTO));
        verify(jwtTokenProvider, never()).generateToken(any());
    }
}