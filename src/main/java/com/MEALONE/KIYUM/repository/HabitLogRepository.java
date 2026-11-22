package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.Habit;
import com.MEALONE.KIYUM.model.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {
    boolean existsByHabitAndDate(Habit habit, LocalDate date);

    List<HabitLog> findByDate(LocalDate date);
}
