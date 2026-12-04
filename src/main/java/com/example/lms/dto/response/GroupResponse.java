package com.example.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record GroupResponse(
        @Schema(description = "ID группы", example = "1")
        Long id,

        @Schema (description = "Название группы", example = "JAVA-2026")
        String name
) {}
