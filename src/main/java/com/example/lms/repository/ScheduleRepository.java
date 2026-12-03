package com.example.lms.repository;

import com.example.lms.entity.Schedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    // График проведения курсов для каждой группы (с пагинацией)
    Page<Schedule> findByGroupId(Long groupId, Pageable pageable);

    // График занятий для каждого преподавателя (с пагинацией)
    Page<Schedule> findByTeacherId(Long teacherId, Pageable pageable);

    // Удаление всего расписания старше 1 года для фоновой задачи @Scheduled
    @Modifying
    @Query("DELETE FROM Schedule AS s WHERE s.endTime < :cutoffDate")
    int deleteAllOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}
