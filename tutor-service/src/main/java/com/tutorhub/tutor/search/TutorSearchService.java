package com.tutorhub.tutor.search;

import com.tutorhub.tutor.common.PageResponse;
import com.tutorhub.tutor.tutor.Tutor;
import com.tutorhub.tutor.tutor.TutorMapper;
import com.tutorhub.tutor.tutor.TutorRepository;
import com.tutorhub.tutor.tutor.TutorResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TutorSearchService {

    private final TutorRepository tutors;
    private final TutorMapper mapper;

    public TutorSearchService(TutorRepository tutors, TutorMapper mapper) {
        this.tutors = tutors;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<TutorResponse> search(TutorSearchCriteria criteria, Pageable pageable) {
        List<Specification<Tutor>> specs = new ArrayList<>();
        if (criteria.subjectId() != null) {
            specs.add(TutorSpecifications.hasSubject(criteria.subjectId()));
        }
        if (criteria.minPrice() != null) {
            specs.add(TutorSpecifications.priceAtLeast(criteria.minPrice()));
        }
        if (criteria.maxPrice() != null) {
            specs.add(TutorSpecifications.priceAtMost(criteria.maxPrice()));
        }
        if (criteria.minRating() != null) {
            specs.add(TutorSpecifications.ratingAtLeast(criteria.minRating()));
        }
        if (criteria.language() != null) {
            specs.add(TutorSpecifications.hasLanguage(criteria.language()));
        }
        if (criteria.text() != null && !criteria.text().isBlank()) {
            specs.add(TutorSpecifications.idIn(tutors.findIdsByText(criteria.text().trim())));
        }

        Page<Tutor> page = tutors.findAll(Specification.allOf(specs), pageable);
        return new PageResponse<>(
                page.getContent().stream().map(mapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}