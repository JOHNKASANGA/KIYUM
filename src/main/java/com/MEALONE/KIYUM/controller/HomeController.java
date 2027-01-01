package com.MEALONE.KIYUM.controller;


import com.MEALONE.KIYUM.model.ClassSession;
import com.MEALONE.KIYUM.model.Opportunity;
import com.MEALONE.KIYUM.model.OpportunityStatus;
import com.MEALONE.KIYUM.model.Task;
import com.MEALONE.KIYUM.repository.*;
import com.MEALONE.KIYUM.service.PushSender;
import com.MEALONE.KIYUM.service.StreakService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class HomeController {
    private final ClassSessionRepository classSessionRepository;
    private final TaskRepository taskRepository;
    private final HabitLogRepository habitLogRepository;
    private final HabitRepository habitRepository;
    private final OpportunityRepository opportunityRepository;
    private final PushSender pushSender;
    private final StreakService streakService;
    public HomeController(ClassSessionRepository classSessionRepository, TaskRepository taskRepository, HabitLogRepository habitLogRepository, HabitRepository habitRepository, OpportunityRepository opportunityRepository, PushSender pushSender, StreakService streakService) {
        this.classSessionRepository = classSessionRepository;
        this.taskRepository = taskRepository;
        this.habitLogRepository = habitLogRepository;
        this.habitRepository = habitRepository;
        this.opportunityRepository = opportunityRepository;
        this.pushSender = pushSender;
        this.streakService = streakService;
    }
    @Transactional(readOnly = true)
    @GetMapping("/")
    public String home(Model model) {
        LocalDate today = LocalDate.now();
        List<ClassSession> classSessions = classSessionRepository.findByDayOrderByStartTimeAsc(today.getDayOfWeek());
        List<Task> tasks = taskRepository.findByDoneFalseOrderByDueAtAsc();
        Set<Long> doneIds = habitLogRepository.findByDate(today)
                .stream()
                .map(log -> log.getHabit().getId())
                .collect(Collectors.toSet());
        List<OpportunityStatus> activeStatuses = List.of(OpportunityStatus.NEW, OpportunityStatus.APPLYING);

        List<Opportunity> opportunities = opportunityRepository.findByStatusInOrderByDeadlineAsc(activeStatuses);
        model.addAttribute("classSessions", classSessions);
        model.addAttribute("tasks", tasks);
        model.addAttribute("habits", habitRepository.findByActiveTrue());
        model.addAttribute("doneIds", doneIds);
        model.addAttribute("opportunities", opportunities);
        model.addAttribute("streaks", streakService.currentStreaks());
        return "home";
    }

    @PostMapping("/push/test")
    public String notification(){
        pushSender.sendToAll("KIYUM test", "Push is working.", "/habits");
        return "redirect:/";
    }
}
