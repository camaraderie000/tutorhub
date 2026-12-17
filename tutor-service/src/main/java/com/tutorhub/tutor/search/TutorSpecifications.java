package com.tutorhub.tutor.search;

import com.tutorhub.tutor.tutor.Tutor;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

final class TutorSpecifications {

    private TutorSpecifications() {
    }

    static Specification<Tutor> hasSubject(long subjectId) {
        return (root, query, cb) -> cb.equal(root.join("subjects").get("id"), subjectId);
    }

    static Specification<Tutor> priceAtLeast(long min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<Long>get("hourlyRate"), min);
    }

    static Specification<Tutor> priceAtMost(long max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<Long>get("hourlyRate"), max);
    }

    static Specification<Tutor> ratingAtLeast(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("ratingAvg"), min);
    }

    static Specification<Tutor> hasLanguage(String language) {
        return (root, query, cb) -> cb.equal(root.get("language"), language);
    }

    static Specification<Tutor> idIn(List<UUID> ids) {
        return (root, query, cb) -> ids.isEmpty() ? cb.disjunction() : root.get("userId").in(ids);
    }
}