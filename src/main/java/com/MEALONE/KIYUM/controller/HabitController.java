package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Habit;
import com.MEALONE.KIYUM.repository.HabitRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HabitController {
    private final HabitRepository habitRepository;

    public HabitController(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }
    @GetMapping("/habits")
    public String habits(Model model) {
        model.addAttribute("habits", habitRepository.findAll());
        return "habits";
    }
    @PostMapping("/habits")
    public String saveHabit(@ModelAttribute Habit habit) {
        habitRepository.save(habit);
        return "redirect:/habits";
    }
}
