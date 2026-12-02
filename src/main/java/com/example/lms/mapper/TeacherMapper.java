package com.example.lms.mapper;

import com.example.lms.dto.request.TeacherRequest;
import com.example.lms.dto.response.TeacherResponse;
import com.example.lms.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TeacherMapper {

    @Mapping(target = "id", ignore = true)
    Teacher toEntity(TeacherRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntity(TeacherRequest request, @MappingTarget Teacher teacher);

    TeacherResponse toResponse(Teacher teacher);
}
