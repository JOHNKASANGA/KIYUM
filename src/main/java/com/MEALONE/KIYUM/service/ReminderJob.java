package com.MEALONE.KIYUM.service;

import com.MEALONE.KIYUM.model.Habit;
import com.MEALONE.KIYUM.repository.HabitLogRepository;
import com.MEALONE.KIYUM.repository.HabitRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Component
public class ReminderJob {
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final PushSender pushSender;


    public ReminderJob(HabitRepository habitRepository, HabitLogRepository habitLogRepository, PushSender pushSender) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.pushSender = pushSender;

    }

    // second 0 of every minute, Lagos time
    @Scheduled(cron = "0 * * * * *", zone = "Africa/Lagos")
    public void habitsReminder(){
        LocalTime now = LocalTime.now(ZoneId.of("Africa/Lagos")).truncatedTo(ChronoUnit.MINUTES);
        LocalDate today=LocalDate.now(ZoneId.of("Africa/Lagos"));
        for(Habit habit :habitRepository.findByActiveTrue()){
            if (now.equals(habit.getReminderTime())&&!habitLogRepository.existsByHabitAndDate(habit, today)){
                pushSender.sendToAll("Time to " + habit.getName(), "Tap to log it when you're done.", "/habits");
            }
        }

    }

}

