package com.MEALONE.KIYUM.controller;


import com.MEALONE.KIYUM.model.ClassSession;
import com.MEALONE.KIYUM.repository.ClassSessionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Controller
public class ClassSessionController {
    private final ClassSessionRepository classSessionRepository;

    public ClassSessionController(ClassSessionRepository classSessionRepository) {
        this.classSessionRepository = classSessionRepository;
    }
    @Transactional(readOnly = true)
    @GetMapping("/classSessions")
    public String classSession(Model model) {/* GET /classSessions: the full week, grouped by day. */

        // day -> its classes. TreeMap keeps the days in enum order, Monday to Sunday
        Map<DayOfWeek, List<ClassSession>> week = classSessionRepository.findAllByOrderByStartTimeAsc()
                .stream()
                .collect(Collectors.groupingBy(ClassSession::getDay, TreeMap::new, Collectors.toList()));
            model.addAttribute("week",week);
        model.addAttribute("today",LocalDate.now().getDayOfWeek());
    return "classSessions";
    }

    @PostMapping("/classSessions")
    public String addClass(@ModelAttribute ClassSession classSession, RedirectAttributes redirectAttributes) {
        if(!classSession.getEndTime().isAfter(classSession.getStartTime())) {
            redirectAttributes.addFlashAttribute("error","Invalid time duration for class");
            return "redirect:/classSessions";
        }
        classSessionRepository.save(classSession);
        return "redirect:/classSessions";
    }

    @PostMapping("/classSessions/{id}/delete")
    public String deleteClass(@PathVariable Long id) {
        classSessionRepository.deleteById(id);
        return "redirect:/classSessions";
    }
}