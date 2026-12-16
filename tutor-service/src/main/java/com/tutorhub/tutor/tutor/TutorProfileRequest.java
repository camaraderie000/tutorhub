package com.tutorhub.tutor.tutor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record TutorProfileRequest(
        @NotBlank @Size(max = 100) String displayName,
        @Size(max = 2000) String bio,
        @NotNull @Positive Long hourlyRate,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotBlank @Pattern(regexp = "[a-z]{2}") String language,
        @NotEmpty @Size(max = 10) Set<Long> subjectIds) {
}