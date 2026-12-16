package com.tutorhub.tutor.tutor;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tutors")
public class TutorController {

    private final TutorService service;

    public TutorController(TutorService service) {
        this.service = service;
    }

    @PutMapping("/me")
    public TutorResponse upsertMine(@AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody TutorProfileRequest request) {
        return service.upsertProfile(UUID.fromString(jwt.getSubject()), request);
    }

    @GetMapping("/me")
    public TutorResponse getMine(@AuthenticationPrincipal Jwt jwt) {
        return service.get(UUID.fromString(jwt.getSubject()));
    }

    @GetMapping("/{userId}")
    public TutorResponse get(@PathVariable UUID userId) {
        return service.get(userId);
    }
}