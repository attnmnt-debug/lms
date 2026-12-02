package com.example.lms.service;


import com.example.lms.dto.request.TeacherRequest;
import com.example.lms.dto.response.TeacherResponse;
import com.example.lms.entity.Teacher;
import com.example.lms.mapper.TeacherMapper;
import com.example.lms.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final TeacherMapper teacherMapper;

    @Transactional
    public TeacherResponse create(TeacherRequest request) {
        Teacher teacher = teacherMapper.toEntity(request);
        Teacher saved =  teacherRepository.save(teacher);
        log.info("Создан преподаватель: {} {} (id={})", saved.getFirstName(), saved.getLastName(), saved.getId());
        return teacherMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TeacherResponse getById(Long id) {
        Teacher teacher = findTeacherOrThrow(id);
        return teacherMapper.toResponse(teacher);
    }

    @Transactional(readOnly = true)
    public Page<TeacherResponse> getAll(Pageable pageable) {
        return teacherRepository.findAll(pageable)
                .map(teacherMapper::toResponse);
    }

    @Transactional
    public TeacherResponse update(Long id, TeacherRequest request) {
        Teacher teacher = findTeacherOrThrow(id);
        teacherMapper.updateEntity(request, teacher);
        log.info("Обновлен преподаватель id={}", id);
        return teacherMapper.toResponse(teacher);
    }

    @Transactional
    public void delete(Long id) {
        if (!teacherRepository.existsById(id)) {
        throw new EntityNotFoundException("Преподаватель с ID " + id + " не найден");
        }
        teacherRepository.deleteById(id);
        log.info("Удален преподаватель id={}", id);
    }

    private Teacher findTeacherOrThrow(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Преподаватель с ID " + id + " не найден"));

    }
}
