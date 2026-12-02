package com.example.lms.mapper;

import com.example.lms.dto.request.CourseRequest;
import com.example.lms.dto.response.CourseResponse;
import com.example.lms.entity.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    Course toEntity(CourseRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    void updateEntity(CourseRequest request, @MappingTarget Course course);

    @Mapping(source = "teacher.id", target = "teacherId")
    @Mapping(target = "teacherFullName", expression =
            "java(course.getTeacher().getFirstName() + \" \" + course.getTeacher().getLastName())")
    CourseResponse toResponse(Course course);
}
