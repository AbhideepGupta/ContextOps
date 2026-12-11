
package com.contextops.backend.service;

import com.contextops.backend.dto.RegisterRequest;
import com.contextops.backend.dto.UserResponse;
import com.contextops.backend.dto.AuthResponse;
import com.contextops.backend.exception.EmailAlreadyExistsException;
import com.contextops.backend.service.JwtService;
import com.contextops.backend.entity.User;
import com.contextops.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.contextops.backend.dto.LoginRequest;
import com.contextops.backend.exception.InvalidCredentialsException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException(
                    "Email is already registered"
            );
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(email);

        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("USER");

        User savedUser = userRepository.save(user);
        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getCreatedAt()
        );
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user.getEmail());

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );

        return new AuthResponse(
                token,
                "Bearer",
                userResponse
        );
    }

}
