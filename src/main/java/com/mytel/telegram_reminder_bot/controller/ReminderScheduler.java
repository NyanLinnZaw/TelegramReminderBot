package com.mytel.telegram_reminder_bot.controller;

import com.mytel.telegram_reminder_bot.repository.BotUserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReminderScheduler {

    private final ReminderBot bot;
    private final BotUserRepository repo;

    public ReminderScheduler(ReminderBot bot, BotUserRepository repo) {
        this.bot = bot;
        this.repo = repo;
    }

    /**
     * 8:45 AM - Monday to Saturday
     */
    @Scheduled(cron = "0 45 8 ? * MON-FRI")
    public void dailyMeeting() {
        repo.findByActiveTrue()
                .forEach(user ->
                        bot.sendMessage(user.getChatId(), "🕘 Daily Meeting")
                );
    }

    /**
     * 5:00 PM - Monday to Friday
     */
    @Scheduled(cron = "0 0 17 ? * MON-FRI")
    public void logWork() {
        repo.findByActiveTrue()
                .forEach(user ->
                        bot.sendMessage(user.getChatId(), "📝 Log Work")
                );
    }
}
