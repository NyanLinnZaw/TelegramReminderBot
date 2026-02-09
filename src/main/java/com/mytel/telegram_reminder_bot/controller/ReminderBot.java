package com.mytel.telegram_reminder_bot.controller;

import com.mytel.telegram_reminder_bot.entity.BotUser;
import com.mytel.telegram_reminder_bot.repository.BotUserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class ReminderBot extends TelegramLongPollingBot {

    @Value("${telegram.bot.token}")
    private String token;

    @Value("${telegram.bot.username}")
    private String username;

    private final BotUserRepository userRepo;

    public ReminderBot(BotUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @PostConstruct
    public void init() {
        System.out.println("Telegram Bot started! Username=" + username);
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public void onUpdateReceived(Update update) {

        System.out.println("Received update: " + update);

        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        Long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText();

        switch (text) {
            case "/start" -> registerUser(chatId);
            case "/stop" -> stopUser(chatId);
            case "/status" -> status(chatId);
            default -> sendMessage(chatId, helpText());
        }
    }

    private void registerUser(Long chatId) {
        userRepo.save(new BotUser(chatId));
        sendMessage(chatId,
                "✅ You are registered!\n" +
                        "⏰ Daily Meeting: 8:45 AM (Mon–Fri)\n" +
                        "📝 Log Work: 5:00 PM (Mon–Fri)");
    }

    private void stopUser(Long chatId) {
        userRepo.findById(chatId).ifPresent(user -> {
            user.setActive(false);
            userRepo.save(user);
        });
        sendMessage(chatId, "⛔ Reminders stopped");
    }

    private void status(Long chatId) {
        boolean active = userRepo.findById(chatId)
                .map(BotUser::isActive)
                .orElse(false);

        sendMessage(chatId,
                active ? "✅ Reminders are ON" : "⛔ Reminders are OFF");
    }

    private String helpText() {
        return """
        🤖 Reminder Bot Commands
        /start  - Enable reminders
        /stop   - Disable reminders
        /status - Check reminder status
        """;
    }

    public void sendMessage(Long chatId, String text) {
        try {
            execute(new SendMessage(chatId.toString(), text));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
