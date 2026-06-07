package ru.university.textbot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import ru.university.textbot.config.BotConfig;

public class TextBotApplication {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("🚀 ЗАПУСК БОТА — ВАРИАНТ 2: ПЕРЕВОДЧИК-ТРЕНАЖЁР");
        System.out.println("========================================");

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new QuizBot());

            System.out.println("✅ Бот успешно запущен!");
            System.out.println("🤖 Имя бота: @" + BotConfig.BOT_USERNAME);
            System.out.println("📊 Ожидание сообщений...");
            System.out.println("Для остановки нажмите Ctrl+C");
            System.out.println("========================================");

        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка регистрации бота: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
