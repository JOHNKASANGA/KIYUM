package com.MEALONE.KIYUM.service;

import com.MEALONE.KIYUM.model.HabitLog;
import com.MEALONE.KIYUM.repository.HabitLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Works out each habit's current streak. Used by the Today and Habits pages. */
@Service
public class StreakService {
    private final HabitLogRepository habitLogRepository;

    public StreakService(HabitLogRepository habitLogRepository) {
        this.habitLogRepository = habitLogRepository;
    }

    /** habit id -> days in a row, e.g. {1=5, 2=3}. Habits never logged are left out. */
    public Map<Long, Integer> currentStreaks() {
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Lagos"));

        // habit id -> the set of days it was logged
        Map<Long, Set<LocalDate>> daysByHabit = habitLogRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(log -> log.getHabit().getId(),
                        Collectors.mapping(HabitLog::getDate, Collectors.toSet())));

        Map<Long, Integer> streaks = new HashMap<>();
        daysByHabit.forEach((habitId, days) -> streaks.put(habitId, countBack(days, today)));
        return streaks;
    }

    private int countBack(Set<LocalDate> days, LocalDate today) {
        // not logged today yet: start from yesterday, so the streak isn't lost in the morning
        LocalDate day = days.contains(today) ? today : today.minusDays(1);
        int count = 0;
        while (days.contains(day)) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }
}