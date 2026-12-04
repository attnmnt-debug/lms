package com.example.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record CourseResponse(
        @Schema(description = "ID курса", example = "1")
        Long id,

        @Schema(description = "Название курса", example = "Spring Boot")
        String name,

        @Schema(description = "Описание курса", example = "JPA Hibernate")
        String description,

        @Schema(description = "ID преподавателя", example = "1")
        Long teacherId,

        @Schema(description = "ФИ преподавателя", example = "Иван Петров")
        String teacherFullName
) {}
