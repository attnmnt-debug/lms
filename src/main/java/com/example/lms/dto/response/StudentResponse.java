package com.example.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record StudentResponse(
        @Schema(description = "ID студента", example = "1")
        Long id,

        @Schema(description = "Имя", example = "Алексей")
        String firstName,

        @Schema(description = "Фамилия", example = "Смирнов")
        String lastName,

        @Schema(description = "Группы, в которых состоит студент")
        Set<GroupResponse> groups
) {}
