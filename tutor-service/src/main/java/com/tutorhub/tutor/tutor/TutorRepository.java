package com.tutorhub.tutor.tutor;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRepository extends JpaRepository<Tutor, UUID> {
}