package com.tutorhub.tutor.search;

import java.math.BigDecimal;

public record TutorSearchCriteria(
        String text,
        Long subjectId,
        Long minPrice,
        Long maxPrice,
        BigDecimal minRating,
        String language) {
}