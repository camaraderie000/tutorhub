package com.tutorhub.tutor.tutor;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TutorRepository extends JpaRepository<Tutor, UUID>, JpaSpecificationExecutor<Tutor> {

    @Query(value = "SELECT user_id FROM tutors WHERE search_vector @@ websearch_to_tsquery('simple', :q)",
            nativeQuery = true)
    List<UUID> findIdsByText(@Param("q") String q);
}