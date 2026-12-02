package com.example.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record TeacherResponse(
        @Schema(description = "ID преподавателя", example = "1")
        Long id,

        @Schema(description = "Имя", example = "Иван")
        String firstName,

        @Schema(description = "Фамилия", example = "Петров")
        String lastName
) {}
