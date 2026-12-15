package com.tutorhub.user.auth;

import com.tutorhub.user.auth.dto.RegisterRequest;
import com.tutorhub.user.auth.dto.UserResponse;
import com.tutorhub.user.user.Role;
import com.tutorhub.user.user.User;
import com.tutorhub.user.user.UserMapper;
import com.tutorhub.user.user.UserRepository;
import java.util.Locale;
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

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, UserMapper mapper) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STUDENT or TUTOR");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = users.save(new User(
                email, passwordEncoder.encode(request.password()), request.name().trim(), request.role()));
        return mapper.toResponse(user);
    }
}