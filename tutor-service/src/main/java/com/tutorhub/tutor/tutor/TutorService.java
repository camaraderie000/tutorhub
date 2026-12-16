package com.tutorhub.tutor.tutor;

import com.tutorhub.tutor.subject.Subject;
import com.tutorhub.tutor.subject.SubjectRepository;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TutorService {

    private final TutorRepository tutors;
    private final SubjectRepository subjects;
    private final TutorMapper mapper;

    public TutorService(TutorRepository tutors, SubjectRepository subjects, TutorMapper mapper) {
        this.tutors = tutors;
        this.subjects = subjects;
        this.mapper = mapper;
    }

    @Transactional
    public TutorResponse upsertProfile(UUID userId, TutorProfileRequest request) {
        List<Subject> found = subjects.findAllById(request.subjectIds());
        if (found.size() != request.subjectIds().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown subject id");
        }
        Tutor tutor = tutors.findById(userId).orElseGet(() -> new Tutor(userId));
        tutor.updateProfile(request.displayName().trim(), request.bio(), request.hourlyRate(),
                request.currency(), request.language(), new HashSet<>(found));
        return mapper.toResponse(tutors.save(tutor));
    }

    @Transactional(readOnly = true)
    public TutorResponse get(UUID userId) {
        return tutors.findById(userId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }
}