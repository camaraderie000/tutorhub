package com.tutorhub.tutor.search;

import com.tutorhub.tutor.common.PageResponse;
import com.tutorhub.tutor.tutor.TutorResponse;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tutors")
public class TutorSearchController {

    private final TutorSearchService service;

    public TutorSearchController(TutorSearchService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<TutorResponse> search(
            @RequestParam(required = false) @Size(max = 100) String q,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) @Min(0) Long minPrice,
            @RequestParam(required = false) @Min(0) Long maxPrice,
            @RequestParam(required = false) @DecimalMin("0") @DecimalMax("5") BigDecimal minRating,
            @RequestParam(required = false) @Pattern(regexp = "[a-z]{2}") String language,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "RATING") TutorSort sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        Sort sort = Sort.by(direction, sortBy.property()).and(Sort.by("userId"));
        return service.search(
                new TutorSearchCriteria(q, subjectId, minPrice, maxPrice, minRating, language),
                PageRequest.of(page, size, sort));
    }
}