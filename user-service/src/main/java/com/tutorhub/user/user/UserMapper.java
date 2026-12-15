package com.tutorhub.user.user;

import com.tutorhub.user.auth.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "displayName", target = "name")
    UserResponse toResponse(User user);
}