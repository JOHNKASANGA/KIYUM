package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.ClassSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface ClassSessionRepository extends JpaRepository<ClassSession, Long> {
    List<ClassSession> findByDayOrderByStartTimeAsc(DayOfWeek day);
    List<ClassSession> findAllByOrderByStartTimeAsc();
}
