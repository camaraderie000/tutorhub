package com.tutorhub.tutor.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tutorhub.tutor.common.PageResponse;
import com.tutorhub.tutor.subject.SubjectRepository;
import com.tutorhub.tutor.tutor.TutorProfileRequest;
import com.tutorhub.tutor.tutor.TutorResponse;
import com.tutorhub.tutor.tutor.TutorService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class TutorSearchIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    TutorService tutorService;
    @Autowired
    TutorSearchService searchService;
    @Autowired
    SubjectRepository subjectRepository;
    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void cleanUp() {
        jdbc.update("DELETE FROM tutors");
    }

    @Test
    void fullTextSearchFindsByBioAndName() {
        create("Anna", "Experienced mathematics teacher", 2000, "en", "Mathematics");
        create("Boris", "Piano and guitar lessons", 3000, "en", "English");

        assertEquals(List.of("Anna"), names(search(criteria("mathematics", null, null, null, null, null))));
        assertEquals(List.of("Boris"), names(search(criteria("boris", null, null, null, null, null))));
        assertEquals(0, search(criteria("chemistry", null, null, null, null, null)).totalElements());
    }

    @Test
    void priceRangeFilter() {
        create("A", "x", 1000, "en", "Mathematics");
        create("B", "x", 3000, "en", "Mathematics");
        create("C", "x", 5000, "en", "Mathematics");

        assertEquals(List.of("B"), names(search(criteria(null, null, 2000L, 4000L, null, null))));
    }

    @Test
    void languageSubjectAndRatingFilters() {
        UUID a = create("A", "x", 1000, "en", "Mathematics");
        create("B", "x", 1000, "de", "Mathematics");
        create("C", "x", 1000, "en", "Physics");
        jdbc.update("UPDATE tutors SET rating_avg = 4.5 WHERE user_id = ?", a);

        assertEquals(List.of("A"), names(search(criteria(null, subjectId("Mathematics"), null, null, null, "en"))));
        assertEquals(List.of("A"), names(search(criteria(null, null, null, null, new BigDecimal("4"), null))));
    }

    @Test
    void paginationAndSorting() {
        for (int i = 1; i <= 5; i++) {
            create("T" + i, "x", i * 1000L, "en", "Mathematics");
        }
        PageResponse<TutorResponse> page = searchService.search(
                criteria(null, null, null, null, null, null),
                PageRequest.of(1, 2, Sort.by("hourlyRate")));

        assertEquals(5, page.totalElements());
        assertEquals(3, page.totalPages());
        assertEquals(List.of("T3", "T4"), names(page));
    }

    private PageResponse<TutorResponse> search(TutorSearchCriteria criteria) {
        return searchService.search(criteria, PageRequest.of(0, 10, Sort.by("hourlyRate")));
    }

    private static TutorSearchCriteria criteria(String text, Long subjectId, Long minPrice, Long maxPrice,
                                                BigDecimal minRating, String language) {
        return new TutorSearchCriteria(text, subjectId, minPrice, maxPrice, minRating, language);
    }

    private static List<String> names(PageResponse<TutorResponse> page) {
        return page.content().stream().map(TutorResponse::displayName).toList();
    }

    private Long subjectId(String name) {
        return subjectRepository.findAll().stream()
                .filter(s -> s.getName().equals(name)).findFirst().orElseThrow().getId();
    }

    private UUID create(String name, String bio, long rate, String language, String subject) {
        UUID id = UUID.randomUUID();
        tutorService.upsertProfile(id,
                new TutorProfileRequest(name, bio, rate, "EUR", language, Set.of(subjectId(subject))));
        return id;
    }
}