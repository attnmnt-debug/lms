package com.example.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record GroupRequest(
        @Schema(description = "Название учебной группы", example = "JAVA-2026")
        @NotBlank(message = "Название группы не может быть пустым")
        String name
) {}
