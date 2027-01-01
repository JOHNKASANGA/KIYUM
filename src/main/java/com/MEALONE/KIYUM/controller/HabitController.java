package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Habit;
import com.MEALONE.KIYUM.model.HabitLog;
import com.MEALONE.KIYUM.repository.HabitLogRepository;
import com.MEALONE.KIYUM.repository.HabitRepository;
import com.MEALONE.KIYUM.service.StreakService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class HabitController {
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final StreakService streakService;
    public HabitController(HabitRepository habitRepository, HabitLogRepository habitLogRepository, StreakService streakService) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.streakService = streakService;
    }
    @Transactional(readOnly = true)
    @GetMapping("/habits")
    public String habits(Model model) {
        // ids of habits already logged today, e.g. {1, 2}
        Set<Long> doneIds = habitLogRepository.findByDate(LocalDate.now())
                .stream()
                .map(log -> log.getHabit().getId())
                .collect(Collectors.toSet());

        model.addAttribute("habits", habitRepository.findAll());
        model.addAttribute("doneIds", doneIds);
        model.addAttribute("streaks", streakService.currentStreaks());
        return "habits";
    }

    @PostMapping("/habits")
    public String saveHabit(@ModelAttribute Habit habit) {
        habitRepository.save(habit);
        return "redirect:/habits";
    }

    @PostMapping("/habits/{id}/done")
    public String doneHabit(@PathVariable Long id) {
        Habit habit = habitRepository.findById(id).orElseThrow();

        if (!habitLogRepository.existsByHabitAndDate(habit, LocalDate.now())) {
            HabitLog habitLog = new HabitLog();
            habitLog.setHabit(habit);
            habitLog.setDate(LocalDate.now());
            try {
                habitLogRepository.save(habitLog);
            } catch (DataIntegrityViolationException e) {
                // already logged today (double press) — ignore
            }
        }
        return "redirect:/habits";
    }
    @PostMapping("/habits/{id}/toggle")
    public String toggleHabit(@PathVariable Long id) {
        // paused becomes active, active becomes paused
        Habit habit=habitRepository.findById(id).orElseThrow();
        habit.setActive(!habit.isActive());
        habitRepository.save(habit);
        return "redirect:/habits";
    }
}