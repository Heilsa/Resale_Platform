package com.skypro.service;

import com.skypro.dto.auth.LoginDTO;
import com.skypro.dto.auth.RegisterDTO;
import com.skypro.exception.ApiException;
import com.skypro.model.User;
import com.skypro.model.enums.Role;
import com.skypro.repository.UserRepository;
import com.skypro.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для аутентификации и регистрации пользователей.
 * <p>
 * Предоставляет методы для входа в систему и создания новых пользователей.
 * Регистрация включает проверку уникальности имени пользователя и email,
 * шифрование пароля с помощью BCrypt и сохранение пользователя в базе данных.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Регистрирует нового пользователя в системе.
     * <p>
     * Проверяет, что имя пользователя и email не заняты,
     * шифрует пароль, присваивает роль USER и сохраняет пользователя в базе данных.
     * </p>
     *
     * @param registerDTO данные для регистрации
     * @throws ApiException если имя пользователя или email уже заняты (HTTP 409)
     */
    @Transactional
    public void register(RegisterDTO registerDTO) {
        log.info("Registering new user: {}", registerDTO.getUsername());

        if (userRepository.existsByUsername(registerDTO.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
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

    /**
     * Выполняет вход пользователя в систему.
     * <p>
     * Аутентифицирует пользователя по имени пользователя и паролю.
     * При успешной аутентификации генерирует и возвращает JWT токен.
     * </p>
     *
     * @param loginDTO данные для входа
     * @return JWT токен для авторизации
     * @throws BadCredentialsException если имя пользователя или пароль неверны
     */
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