package com.example.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
        @Schema(description = "Название курса", example = "Spring Boot")
        @NotBlank(message = "Название курса не может быть пустым")
        String name,

        @Schema(description = "Описание курса", example = "JPA Hibernate")
        String description,

        @Schema(description = "ID преподавателя, ведущего курс", example = "1")
        @NotNull(message = "ID преподавателя обязателен")
        Long teacherId
) {}
