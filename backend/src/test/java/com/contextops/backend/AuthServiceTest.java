
package com.contextops.backend;

import com.contextops.backend.dto.AuthResponse;
import com.contextops.backend.dto.LoginRequest;
import com.contextops.backend.dto.RegisterRequest;
import com.contextops.backend.dto.UserResponse;
import com.contextops.backend.entity.User;
import com.contextops.backend.exception.EmailAlreadyExistsException;
import com.contextops.backend.exception.InvalidCredentialsException;
import com.contextops.backend.repository.UserRepository;
import com.contextops.backend.service.AuthService;
import com.contextops.backend.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                jwtService
        );
    }

    @Test
    void register_shouldCreateNewUser() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "password123"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.register(request);

        assertEquals("Test User", response.name());
        assertEquals("test@example.com", response.email());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void register_shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "password123"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_shouldReturnAuthResponseForValidCredentials() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "password123"
        );

        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("hashed-password");
        user.setRole("USER");

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )).thenReturn(true);

        when(jwtService.generateToken(user.getEmail()))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("test-jwt-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("test@example.com", response.user().email());
    }

    @Test
    void login_shouldThrowExceptionForInvalidPassword() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "wrong-password"
        );

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashed-password");

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void register_shouldNormalizeEmail() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "  TEST@GMAIL.COM  ",
                "password123"
        );

        when(userRepository.existsByEmail("test@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.register(request);

        assertEquals("test@gmail.com", response.email());
    }
    @Test
    void login_shouldNormalizeEmail() {

        LoginRequest request = new LoginRequest(
                "  TEST@GMAIL.COM  ",
                "password123"
        );

        User user = new User();
        user.setEmail("test@gmail.com");
        user.setPassword("hashed-password");
        user.setRole("USER");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "hashed-password"))
                .thenReturn(true);

        when(jwtService.generateToken("test@gmail.com"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("test@gmail.com", response.user().email());
    }
}
