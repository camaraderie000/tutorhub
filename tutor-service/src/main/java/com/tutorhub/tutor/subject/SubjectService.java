package com.tutorhub.tutor.subject;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class SubjectService {

    private final SubjectRepository repository;
    private final SubjectMapper mapper;

    public SubjectService(SubjectRepository repository, SubjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<SubjectResponse> list() {
        return repository.findAll(Sort.by("name")).stream().map(mapper::toResponse).toList();
    }
}