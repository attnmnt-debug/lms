package com.example.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record ScheduleResponse(
        @Schema(description = "ID занятия в расписании", example = "1")
        Long id,

        @Schema(description = "ID группы", example = "1")
        Long groupId,

        @Schema(description = "Название группы", example = "JAVA-2026")
        String groupName,

        @Schema(description = "ID преподавателя", example = "1")
        Long teacherId,

        @Schema(description = "ФИ преподавателя", example = "Иван Петров")
        String teacherFullName,

        @Schema(description = "ID курса", example = "1")
        Long courseId,

        @Schema(description = "Название курса", example = "Spring Boot")
        String courseName,

        @Schema(description = "Дата и время начала", example = "2026-12-10T10:00:00")
        LocalDateTime startTime,

        @Schema(description = "Дата и время окончания", example = "2026-12-10T11:30:00")
        LocalDateTime endTime
) {}
