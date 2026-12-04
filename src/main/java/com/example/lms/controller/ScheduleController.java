package com.example.lms.controller;

import com.example.lms.dto.request.ScheduleRequest;
import com.example.lms.dto.response.ScheduleResponse;
import com.example.lms.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Расписание", description = "Назначение занятий и просмотр графиков групп и преподавателей")
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "Назначить время проведения курса для группы")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleResponse create(@Valid @RequestBody ScheduleRequest request) {
        return scheduleService.create(request);
    }

    @Operation(summary = "Просмотреть график проведения курсов для конкретной группы")
    @GetMapping("/group/{groupId}")
    public Page<ScheduleResponse> getByGroup(
            @PathVariable Long groupId,
            @ParameterObject @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        return scheduleService.getByGroupId(groupId, pageable);
    }

    @Operation(summary = "Просмотреть график занятий для конкретного преподавателя")
    @GetMapping("/teacher/{teacherId}")
    public Page<ScheduleResponse> getByTeacher(
            @PathVariable Long teacherId,
            @ParameterObject @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        return scheduleService.getByTeacherId(teacherId, pageable);
    }

    @Operation(summary = "Изменить время или параметры занятия в расписании")
    @PutMapping("/{id}")
    public ScheduleResponse update(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return scheduleService.update(id, request);
    }

    @Operation(summary = "Удалить занятие из расписания")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        scheduleService.delete(id);
    }
}
