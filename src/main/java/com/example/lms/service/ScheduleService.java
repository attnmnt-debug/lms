package com.example.lms.service;

import com.example.lms.dto.request.ScheduleRequest;
import com.example.lms.dto.response.ScheduleResponse;
import com.example.lms.entity.Course;
import com.example.lms.entity.Group;
import com.example.lms.entity.Schedule;
import com.example.lms.entity.Teacher;
import com.example.lms.mapper.ScheduleMapper;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.GroupRepository;
import com.example.lms.repository.ScheduleRepository;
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
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final ScheduleMapper scheduleMapper;

    @Transactional
    public ScheduleResponse create(ScheduleRequest request) {
        validateTimeRange(request);

        Group group = findGroupOrThrow(request.groupId());
        Teacher teacher = findTeacherOrThrow(request.teacherId());
        Course course = findCourseOrThrow(request.courseId());

        validateCourseTeacher(course, teacher);

        Schedule schedule = scheduleMapper.toEntity(request);
        schedule.setGroup(group);
        schedule.setTeacher(teacher);
        schedule.setCourse(course);

        Schedule saved = scheduleRepository.save(schedule);
        log.info("Назначено занятие id={} для группы '{}' по курсу '{}'", saved.getId(), group.getName(), course.getName());
        return scheduleMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ScheduleResponse> getByGroupId(Long groupId, Pageable pageable) {
        if(!groupRepository.existsById(groupId)) {
            throw new EntityNotFoundException("Группа с ID " + groupId + " не найдена");
        }
        return scheduleRepository.findByGroupId(groupId, pageable)
                .map(scheduleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ScheduleResponse> getByTeacherId(Long teacherId, Pageable pageable) {
        if(!teacherRepository.existsById(teacherId)) {
            throw new EntityNotFoundException("Преподаватель с ID " + teacherId + " не найден");
        }
        return scheduleRepository.findByTeacherId(teacherId, pageable)
                .map(scheduleMapper::toResponse);
    }

    @Transactional
    public ScheduleResponse update(Long id, ScheduleRequest request) {
        validateTimeRange(request);

        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Занятие в расписании с ID " + id + " не найдено"));

        Group group = findGroupOrThrow(request.groupId());
        Teacher teacher = findTeacherOrThrow(request.teacherId());
        Course course = findCourseOrThrow(request.courseId());
        validateCourseTeacher(course, teacher);

        scheduleMapper.updateEntity(request, schedule);
        schedule.setGroup(group);
        schedule.setTeacher(teacher);
        schedule.setCourse(course);

        log.info("Обновлено расписание id={}", id);
        return scheduleMapper.toResponse(schedule);
    }

    @Transactional
    public void delete(Long id) {
        if(!scheduleRepository.existsById(id)) {
            throw new EntityNotFoundException("Занятие в расписании с ID " + id + " не найдено");
        }
        scheduleRepository.deleteById(id);
        log.info("Удалено занятие из расписания id={}", id);
    }

    private void validateTimeRange(ScheduleRequest request) {
        if(!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("Время окончания занятия должно быть позже времени начала");
        }
    }

    private void validateCourseTeacher(Course course, Teacher teacher) {
        if(!course.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Курс " + course.getName() + " ведёт другой преподаватель");
        }
    }

    private Group findGroupOrThrow(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Группа с ID " + id + " не найдена"));
    }

    private Teacher findTeacherOrThrow(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Преподаватель с ID " + id + " не найден"));
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Курс с ID " + id + " не найден"));
    }
}
