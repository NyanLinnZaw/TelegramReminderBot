package com.mytel.telegram_reminder_bot.repository;

import com.mytel.telegram_reminder_bot.entity.BotUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BotUserRepository extends JpaRepository<BotUser, Long> {
    List<BotUser> findByActiveTrue();
}
