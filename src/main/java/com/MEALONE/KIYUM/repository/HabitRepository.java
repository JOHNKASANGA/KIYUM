package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HabitRepository extends JpaRepository<Habit, Long> {
}
