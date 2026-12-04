package com.example.lms.service;

import com.example.lms.dto.request.StudentRequest;
import com.example.lms.dto.response.StudentResponse;
import com.example.lms.entity.Group;
import com.example.lms.entity.Student;
import com.example.lms.mapper.StudentMapper;
import com.example.lms.repository.GroupRepository;
import com.example.lms.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final StudentMapper studentMapper;

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Set<Group> groups = resolveGroupsOrThrow(request.groupIds());

        Student student = studentMapper.toEntity(request);
        groups.forEach(student::addGroup);

        Student saved = studentRepository.save(student);
        log.info("Зачислен студент {} {} (id={}) в {} гр.",
                saved.getFirstName(), saved.getLastName(), saved.getId(), groups.size());
        return studentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        Student student = findStudentWithGroupsOrThrow(id);
        return studentMapper.toResponse(student);
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> getAll(Pageable pageable) {
        return studentRepository.findAll(pageable)
                .map(studentMapper::toResponse);
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudentWithGroupsOrThrow(id);
        Set<Group> newGroups = resolveGroupsOrThrow(request.groupIds());

        studentMapper.updateEntity(request, student);

        new HashSet<>(student.getGroups()).forEach(student::removeGroup);
        newGroups.forEach(student::addGroup);

        log.info("Обновлены данные студента id={}", id);
        return studentMapper.toResponse(student);
    }

    @Transactional
    // объединение студента в дополнительную группу
    public StudentResponse addStudentToGroup(Long studentId, Long groupId) {

        Student student = findStudentWithGroupsOrThrow(studentId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Группа с ID " + groupId + " не найдена"));

        student.addGroup(group);
        log.info("Студент id={} добавлен в группу '{}' (id={})", studentId, group.getName(), group.getId());
        return studentMapper.toResponse(student);
    }

    @Transactional
    public StudentResponse removeStudentFromGroup(Long studentId, Long groupId) {
        Student student = findStudentWithGroupsOrThrow(studentId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Группа с ID " + groupId + " не найдена"));

        if(student.getGroups().size() <= 1 && student.getGroups().contains(group)) {
            throw new IllegalStateException("Нельзя исключать студента из последней группы, он должен состоять минимум в одной группе");
        }
        student.removeGroup(group);
        log.info("Студент id={} исключен из группы id={}", studentId, groupId);
        return studentMapper.toResponse(student);
    }

    @Transactional
    public void delete(Long id) {
        if(!studentRepository.existsById(id)) {
            throw new EntityNotFoundException("Студент с ID " + id + " не найден");
        }
        studentRepository.deleteById(id);
        log.info("Удален студент id={}", id);
    }

    private Student findStudentWithGroupsOrThrow(Long id) {
        return studentRepository.findByIdWithGroups(id)
                .orElseThrow(() -> new EntityNotFoundException("Студент с ID " + id + " не найден"));
    }

    private Set<Group> resolveGroupsOrThrow(Set<Long> groupIds) {
        Set<Group> foundGroups = new HashSet<>(groupRepository.findAllById(groupIds));
        if(foundGroups.size() != groupIds.size()) {
            throw new EntityNotFoundException("Одна или несколько указанных групп не найдены");
        }
        return foundGroups;
    }






}
