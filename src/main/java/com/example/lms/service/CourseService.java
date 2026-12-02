package com.example.lms.service;

import com.example.lms.dto.request.CourseRequest;
import com.example.lms.dto.response.CourseResponse;
import com.example.lms.entity.Course;
import com.example.lms.entity.Teacher;
import com.example.lms.mapper.CourseMapper;
import com.example.lms.repository.CourseRepository;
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
public class CourseService {
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final CourseMapper courseMapper;

    @Transactional
    public CourseResponse create(CourseRequest request) {
        Teacher teacher = findTeacherOrThrow(request.teacherId());
        Course course = courseMapper.toEntity(request);
        course.setTeacher(teacher);

        Course saved =  courseRepository.save(course);
        log.info("Создан курс '{}' (id={}), преподаватель id={}", saved.getName(), saved.getId(), teacher.getId());
        return courseMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CourseResponse getById(Long id) {
        Course course = findCourseOrThrow(id);
        return courseMapper.toResponse(course);
    }

    @Transactional(readOnly = true)
    public Page<CourseResponse> getAll(Pageable pageable) {
        return courseRepository.findAll(pageable)
                .map(courseMapper::toResponse);
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findCourseOrThrow(id);
        Teacher teacher = findTeacherOrThrow(request.teacherId());

        courseMapper.updateEntity(request, course);
        course.setTeacher(teacher);

        log.info("Обновлен курс id={}", id);
        return courseMapper.toResponse(course);
    }

    @Transactional
    public void delete(Long id) {
        if(!courseRepository.existsById(id)) {
            throw new EntityNotFoundException("Курс с ID " + id + " не найден");
        }
        courseRepository.deleteById(id);
        log.info("Удален курс id={}", id);
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Курс с ID " + id + " не найден"));
    }

    private Teacher findTeacherOrThrow(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Преподаватель с ID " + id + " не найден"));
    }
}
