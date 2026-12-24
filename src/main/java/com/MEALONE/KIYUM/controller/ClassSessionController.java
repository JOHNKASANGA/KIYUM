package com.MEALONE.KIYUM.controller;


import com.MEALONE.KIYUM.model.ClassSession;
import com.MEALONE.KIYUM.repository.ClassSessionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ClassSessionController {
    private final ClassSessionRepository classSessionRepository;

    public ClassSessionController(ClassSessionRepository classSessionRepository) {
        this.classSessionRepository = classSessionRepository;
    }

    @GetMapping("/classSessions")
    public String classSession(Model model) {//GET /classes: today's classes, earliest first. */
        List<ClassSession> classSessions = classSessionRepository.findByDayOrderByStartTimeAsc(LocalDate.now().getDayOfWeek());
        model.addAttribute("classSessions",classSessions);
    return "classSessions";
    }

    @PostMapping("/classSessions")
    public String addClass(@ModelAttribute ClassSession classSession) {
        classSessionRepository.save(classSession);
        return "redirect:/classSessions";
    }

    @PostMapping("/classSessions/{id}/delete")
    public String deleteClass(@PathVariable Long id) {
        classSessionRepository.deleteById(id);
        return "redirect:/classSessions";
    }
}