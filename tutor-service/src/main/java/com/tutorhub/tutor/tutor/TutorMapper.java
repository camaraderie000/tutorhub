package com.tutorhub.tutor.tutor;

import com.tutorhub.tutor.subject.SubjectMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = SubjectMapper.class)
public interface TutorMapper {

    TutorResponse toResponse(Tutor tutor);
}