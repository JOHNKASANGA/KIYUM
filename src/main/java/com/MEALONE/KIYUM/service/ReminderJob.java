package com.MEALONE.KIYUM.service;

import com.MEALONE.KIYUM.model.*;
import com.MEALONE.KIYUM.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Sends reminders on a schedule. Needs @EnableScheduling on KiyumApplication.
 */
@Component
public class ReminderJob {
    private final OpportunityRepository opportunityRepository;

    // fixed zone, so reminders are right even if the server runs on UTC
    private static final ZoneId LAGOS = ZoneId.of("Africa/Lagos");
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final ClassSessionRepository classSessionRepository;
    private final TaskRepository taskRepository;
    private final PushSender pushSender;
    private final SkillRepository skillRepository;


    public ReminderJob(HabitRepository habitRepository, HabitLogRepository habitLogRepository,
                       ClassSessionRepository classSessionRepository, TaskRepository taskRepository,
                       PushSender pushSender, OpportunityRepository opportunityRepository, SkillRepository skillRepository) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.classSessionRepository = classSessionRepository;
        this.taskRepository = taskRepository;
        this.pushSender = pushSender;
        this.opportunityRepository = opportunityRepository;
        this.skillRepository = skillRepository;
    }

    /**
     * Every minute: habits due now that aren't logged yet.
     */
    @Scheduled(cron = "0 * * * * *", zone = "Africa/Lagos")
    public void habitReminders() {
        // drop the seconds, or 06:30:00.2 would never equal 06:30
        LocalTime now = LocalTime.now(LAGOS).truncatedTo(ChronoUnit.MINUTES);
        LocalDate today = LocalDate.now(LAGOS);

        for (Habit habit : habitRepository.findByActiveTrue()) {
            // now goes first because reminderTime can be null
            if (now.equals(habit.getReminderTime()) && !habitLogRepository.existsByHabitAndDate(habit, today)) {
                pushSender.sendToAll("Time to " + habit.getName(), "Tap to log it when you're done.", "/habits");
            }
        }
    }

    /**
     * Every minute: classes that start in exactly 30 minutes.
     */
    @Scheduled(cron = "0 * * * * *", zone = "Africa/Lagos")
    public void classReminders() {
        LocalTime now = LocalTime.now(LAGOS).truncatedTo(ChronoUnit.MINUTES);
        LocalDate today = LocalDate.now(LAGOS);

        for (ClassSession session : classSessionRepository.findByDayOrderByStartTimeAsc(today.getDayOfWeek())) {
            if (now.plusMinutes(30).equals(session.getStartTime())) {
                // venue is optional, so only mention it when there is one
                String venue = session.getVenue();
                String body = (venue == null || venue.isBlank())
                        ? "Starts in 30 minutes."
                        : "Starts in 30 minutes · " + venue;
                pushSender.sendToAll(session.getCourse() + " at " + session.getStartTime(), body, "/classSessions");
            }
        }
    }

    /**
     * 08:00 daily: open tasks due in 3 days, tomorrow or today.
     */
    @Scheduled(cron = "0 0 8 * * *", zone = "Africa/Lagos")
    public void taskReminders() {
        LocalDate today = LocalDate.now(LAGOS);

        for (Task task : taskRepository.findByDoneFalseOrderByDueAtAsc()) {
            // compare dates only; the time of day doesn't matter here
            long daysLeft = ChronoUnit.DAYS.between(today, task.getDueAt().toLocalDate());

            // stays null on days when no reminder is due
            String body = null;
            if (daysLeft == 3) body = "Due in 3 days";
            if (daysLeft == 1) body = "Due tomorrow";
            if (daysLeft == 0) body = "Due today at " + task.getDueAt().toLocalTime();

            if (body != null) {
                pushSender.sendToAll(task.getTitle(), body, "/tasks");
            }
        }
    }

    /**
     * 08:00 daily: active opportunities closing in 7, 3 or 1 days, or today.
     */
    @Scheduled(cron = "0 0 8 * * *", zone = "Africa/Lagos")
    public void opportunityDeadlines() {
        LocalDate today = LocalDate.now(LAGOS);
        // APPLIED and SKIPPED ones need no more reminders
        List<OpportunityStatus> active = List.of(OpportunityStatus.NEW, OpportunityStatus.APPLYING);

        for (Opportunity opportunity : opportunityRepository.findByStatusInOrderByDeadlineAsc(active)) {
            // rolling opportunities have nothing to count down to
            if (opportunity.getDeadline() == null) continue;

            long daysLeft = ChronoUnit.DAYS.between(today, opportunity.getDeadline());

            // stays null on days when no reminder is due
            String body = null;
            if (daysLeft == 7) body = "Closes in 7 days";
            if (daysLeft == 3) body = "Closes in 3 days";
            if (daysLeft == 1) body = "Closes tomorrow";
            if (daysLeft == 0) body = "Closes today";

            if (body != null) {
                pushSender.sendToAll(opportunity.getTitle(), body, "/opportunities");
            }
        }
    }

    /**
     * 20:30 every Sunday, after the weekly Claude search at 18:40: what still needs a decision.
     */
    @Scheduled(cron = "0 30 20 * * SUN", zone = "Africa/Lagos")
    public void newOpportunities() {
        List<Opportunity> fresh = opportunityRepository.findByStatusOrderByDeadlineAsc(OpportunityStatus.NEW);
        if (fresh.isEmpty()) return;

        // the list is sorted by deadline, so the first one is the most urgent
        String title = fresh.size() == 1
                ? "1 opportunity to review"
                : fresh.size() + " opportunities to review";
        pushSender.sendToAll(title, "First up: " + fresh.get(0).getTitle(), "/opportunities");
    }

    @Scheduled(cron = "0 00 10 * * SAT", zone = "Africa/Lagos")
    public void skillReminders() {
        Skill lowest = null;
        for (Skill skill : skillRepository.findAll()) {
            if (skill.getPercent() >= 100) continue;
            if (lowest == null || skill.getPercent() < lowest.getPercent()) lowest = skill;


        }
        if (lowest == null) {
            return;
        }
        pushSender.sendToAll( lowest.getName(), lowest.getPercent() + "% completed","/skills");
    }
}