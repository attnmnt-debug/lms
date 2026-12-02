package com.example.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record StudentRequest(
        @Schema(description = "Имя студента", example = "Алексей")
        @NotBlank(message = "Имя студента не может быть пустым")
        String firstName,

        @Schema(description = "Фамилия студента", example = "Смирнов")
        @NotBlank(message = "Фамилия студента не может быть пустой")
        String lastName,

        @Schema(description = "Список ID групп студента (минимум одна)", example = "[1]")
        @NotEmpty(message = "Студент должен состоять минимум в одной группе")
        Set<Long> groupIds
) {}
