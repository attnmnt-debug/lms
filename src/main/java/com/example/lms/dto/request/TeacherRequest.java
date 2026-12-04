package com.example.lms.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record TeacherRequest(
        @Schema(description = "Имя преподавателя", example = "Иван")
        @NotBlank(message = "Имя преподавателя не может быть пустым")
        String firstName,

        @Schema(description = "Фамилия преподавателя", example = "Петров")
        @NotBlank(message = "Фамилия преподавателя не может быть пустой")
        String lastName
) {}
