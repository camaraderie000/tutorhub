package com.tutorhub.user.auth;

import com.tutorhub.user.auth.dto.LoginRequest;
import com.tutorhub.user.auth.dto.RefreshRequest;
import com.tutorhub.user.auth.dto.RegisterRequest;
import com.tutorhub.user.auth.dto.TokenResponse;
import com.tutorhub.user.auth.dto.UserResponse;
import com.tutorhub.user.auth.refresh.RefreshTokenService;
import com.tutorhub.user.config.JwtProperties;
import com.tutorhub.user.user.Role;
import com.tutorhub.user.user.User;
import com.tutorhub.user.user.UserMapper;
import com.tutorhub.user.user.UserRepository;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;
    private final JwtProperties jwtProperties;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, UserMapper mapper,
                       JwtService jwtService, RefreshTokenService refreshTokens, JwtProperties jwtProperties) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STUDENT or TUTOR");
        }
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = users.save(new User(
                email, passwordEncoder.encode(request.password()), request.name().trim(), request.role()));
        return mapper.toResponse(user);
    }

    public TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return tokens(user, refreshTokens.issue(user.getId(), UUID.randomUUID()));
    }

    public TokenResponse refresh(RefreshRequest request) {
        RefreshTokenService.Rotation rotation = refreshTokens.rotate(request.refreshToken());
        User user = users.findById(rotation.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        return tokens(user, rotation.refreshToken());
    }

    private TokenResponse tokens(User user, String refreshToken) {
        return new TokenResponse(jwtService.createAccessToken(user), refreshToken, "Bearer",
                jwtProperties.accessTtl().toSeconds());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}