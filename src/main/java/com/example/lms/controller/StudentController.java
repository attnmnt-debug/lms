package com.example.lms.controller;


import com.example.lms.dto.request.StudentRequest;
import com.example.lms.dto.response.StudentResponse;
import com.example.lms.service.StudentService;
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

@Tag(name = "Студенты", description = "Управление студентами и их составом в группах")
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @Operation(summary = "Добавить нового студента (минимум в одну группу)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @Operation(summary = "Получить студента по ID")
    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @Operation(summary = "Получить всех студентов с пагинацией")
    @GetMapping
    public Page<StudentResponse> getAll(@ParameterObject @PageableDefault(size = 10, sort = "lastName") Pageable pageable) {
        return studentService.getAll(pageable);
    }

    @Operation(summary = "Обновить данные и группы студента")
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @Operation(summary = "Добавить студента в дополнительную группу")
    @PostMapping("/{studentId}/groups/{groupId}")
    public StudentResponse addGroup(@PathVariable Long studentId, @PathVariable Long groupId) {
        return studentService.addStudentToGroup(studentId, groupId);
    }

    @Operation(summary = "Исключить студента из группы (нельзя удалить последнюю группу)")
    @DeleteMapping("/{studentId}/groups/{groupId}")
    public StudentResponse removeGroup(@PathVariable Long studentId, @PathVariable Long groupId) {
        return studentService.removeStudentFromGroup(studentId, groupId);
    }

    @Operation(summary = "Удалить студента")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }

}
