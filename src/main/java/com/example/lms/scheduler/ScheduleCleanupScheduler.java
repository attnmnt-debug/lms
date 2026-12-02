package com.example.lms.scheduler;

import com.example.lms.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleCleanupScheduler {

    private final ScheduleRepository scheduleRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void deleteOldSchedules() {
        LocalDateTime oneYearAgo = LocalDateTime.now().minusYears(1);
        int deletedCount = scheduleRepository.deleteAllOlderThan(oneYearAgo);
        log.info("[SCHEDULER] Очистка устаревшего расписания старше {}: удалено записей = {}", oneYearAgo, deletedCount);
    }
}
