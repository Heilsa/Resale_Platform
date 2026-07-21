package com.skypro.service;

import com.skypro.dto.auth.LoginDTO;
import com.skypro.dto.auth.RegisterDTO;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.UserRepository;
import com.skypro.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public void register(RegisterDTO registerDTO) {
        log.info("Registering new user: {}", registerDTO.getUsername());

        if (userRepository.existsByUsername(registerDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(registerDTO.getUsername())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .firstName(registerDTO.getFirstName())
                .lastName(registerDTO.getLastName())
                .email(registerDTO.getEmail())
                .phone(registerDTO.getPhone())
                .role(Role.USER)
                .enabled(true)
                .build();

        userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());
    }

    public String login(LoginDTO loginDTO) {
        log.info("Login attempt for user: {}", loginDTO.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDTO.getUsername(),
                            loginDTO.getPassword()
                    )
            );

            String token = jwtTokenProvider.generateToken(authentication);
            log.info("User logged in successfully: {}", loginDTO.getUsername());
            return token;
        } catch (BadCredentialsException e) {
            log.warn("Invalid credentials for user: {}", loginDTO.getUsername());
            throw new BadCredentialsException("Invalid username or password");
        }
    }
}