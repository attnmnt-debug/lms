package com.example.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ScheduleRequest(
        @Schema(description = "ID группы", example = "1")
        @NotNull(message = "ID группы обязателен")
        Long groupId,

        @Schema(description = "ID преподавателя", example = "1")
        @NotNull(message = "ID преподавателя обязателен")
        Long teacherId,

        @Schema(description = "ID курса", example = "1")
        @NotNull(message = "ID курса обязателен")
        Long courseId,

        @Schema(description = "Дата и время начала занятий", example = "2026-12-10T10:00:00")
        @NotNull(message = "Дата начала обязательна")
        LocalDateTime startTime,

        @Schema(description = "Дата и время окончания занятий", example = "2026-12-10T11:30:00")
        @NotNull(message = "Дата окончания обязательна")
        LocalDateTime endTime
) {}
