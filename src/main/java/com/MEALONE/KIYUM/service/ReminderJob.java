package com.MEALONE.KIYUM.service;

import com.MEALONE.KIYUM.model.ClassSession;
import com.MEALONE.KIYUM.model.Habit;
import com.MEALONE.KIYUM.model.Task;
import com.MEALONE.KIYUM.repository.ClassSessionRepository;
import com.MEALONE.KIYUM.repository.HabitLogRepository;
import com.MEALONE.KIYUM.repository.HabitRepository;
import com.MEALONE.KIYUM.repository.TaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/** Sends reminders on a schedule. Needs @EnableScheduling on KiyumApplication. */
@Component
public class ReminderJob {
    // fixed zone, so reminders are right even if the server runs on UTC
    private static final ZoneId LAGOS = ZoneId.of("Africa/Lagos");

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final ClassSessionRepository classSessionRepository;
    private final TaskRepository taskRepository;
    private final PushSender pushSender;

    public ReminderJob(HabitRepository habitRepository, HabitLogRepository habitLogRepository,
                       ClassSessionRepository classSessionRepository, TaskRepository taskRepository,
                       PushSender pushSender) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.classSessionRepository = classSessionRepository;
        this.taskRepository = taskRepository;
        this.pushSender = pushSender;
    }

    /** Every minute: habits due now that aren't logged yet. */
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

    /** Every minute: classes that start in exactly 30 minutes. */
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

    /** 08:00 daily: open tasks due in 3 days, tomorrow or today. */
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
}