package com.mytel.telegram_reminder_bot.config;

import com.mytel.telegram_reminder_bot.controller.ReminderBot;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TelegramBotConfig {

    private final ReminderBot reminderBot;

    public TelegramBotConfig(ReminderBot reminderBot) {
        this.reminderBot = reminderBot;
    }

    @PostConstruct
    public void registerBot() {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(reminderBot);
            System.out.println("✅ Bot registered successfully!");
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
