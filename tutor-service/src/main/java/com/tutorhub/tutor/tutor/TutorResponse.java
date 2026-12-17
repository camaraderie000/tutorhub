package com.tutorhub.tutor.tutor;

import com.tutorhub.tutor.subject.SubjectResponse;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record TutorResponse(
        UUID userId,
        String displayName,
        String bio,
        long hourlyRate,
        String currency,
        String language,
        BigDecimal ratingAvg,
        int ratingCount,
        Set<SubjectResponse> subjects) {
}