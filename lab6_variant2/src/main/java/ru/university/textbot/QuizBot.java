package ru.university.textbot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.model.QuizQuestion;
import ru.university.textbot.service.DataLoader;
import ru.university.textbot.service.QuizGame;
import ru.university.textbot.service.SessionManager;

/**
 * Вариант 2: Переводчик-тренажёр.
 * Бот показывает слово на английском, пользователь вводит перевод на русский.
 * При ошибке слово возвращается в конец очереди.
 */
public class QuizBot extends TelegramLongPollingBot {

    private final SessionManager sessionManager;

    public QuizBot() {
        var questions = DataLoader.loadQuestions("words.txt");
        sessionManager = new SessionManager(questions);
        System.out.println("✅ QuizBot (Вариант 2 — Переводчик-тренажёр) инициализирован");
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String message  = update.getMessage().getText();
            long   chatId   = update.getMessage().getChatId();
            long   userId   = update.getMessage().getFrom().getId();
            String userName = update.getMessage().getFrom().getFirstName();

            System.out.println("📨 Получено: " + message + " от " + userName);
            sendMessage(chatId, handleCommand(message, userId, userName));
        }
    }

    private String handleCommand(String message, long userId, String userName) {
        if (message.equals("/start")) return getWelcomeMessage(userName);
        if (message.equals("/help"))  return getHelpMessage();

        if (message.equalsIgnoreCase("/train")) return startTraining(userId, userName);
        if (message.equalsIgnoreCase("/stats")) return sessionManager.getStats(userId);
        if (message.equalsIgnoreCase("/stop"))  return stopTraining(userId);

        // Если пользователь в тренажёре — принимаем ответ
        var session = sessionManager.getSession(userId, userName);
        if (session.isInQuiz()) {
            return handleAnswer(userId, message, session.getCurrentGame());
        }

        return "❓ Неизвестная команда. Используйте /help\n\n💡 Подсказка: /train — начать тренировку!";
    }

    private String startTraining(long userId, String userName) {
        QuizGame game  = sessionManager.startNewQuiz(userId, userName);
        QuizQuestion q = game.getNextQuestion();

        if (q == null) {
            return "❌ Словарь пуст. Обратитесь к администратору.";
        }

        return "🎓 *Тренажёр начат!*\n\n" +
                q.getQuestion() + "\n\n" +
                "📝 Введите перевод на русском языке.\n" +
                "🛑 /stop — завершить тренировку";
    }

    private String handleAnswer(long userId, String answer, QuizGame game) {
        if (!game.isActive()) {
            sessionManager.endQuiz(userId);
            return "🏁 Тренировка завершена! Введите /train для новой.";
        }

        boolean correct = game.checkAnswer(answer);
        sessionManager.recordAnswer(userId, correct);

        String feedback;
        if (correct) {
            feedback = "✅ *Правильно!* Отличная работа!\n\n";
        } else {
            String right = game.getCurrentQuestion().getOriginalText();
            feedback = "❌ *Неправильно.*\n"
                    + "Слово *«" + game.getCurrentQuestion().getEnglishWord() + "»* "
                    + "переводится как *«" + right + "»*.\n"
                    + "Оно вернётся в очередь — попробуешь ещё раз!\n\n";
        }

        QuizQuestion next = game.getNextQuestion();

        if (next == null) {
            sessionManager.endQuiz(userId);
            var session = sessionManager.getSession(userId, "");
            return feedback +
                    "🏆 *Все слова пройдены!*\n\n" +
                    "✅ Правильных: " + session.getCorrectAnswers() + "\n" +
                    "📈 Точность: " + String.format("%.1f", session.getSuccessRate()) + "%\n\n" +
                    "Введите /train для новой тренировки!";
        }

        return feedback + next.getQuestion() + "\n\n" +
                "📊 Осталось в очереди: " + game.getRemainingQuestions();
    }

    private String stopTraining(long userId) {
        sessionManager.endQuiz(userId);
        return "🛑 Тренировка остановлена.\nВведите /train чтобы начать заново.";
    }

    private String getWelcomeMessage(String userName) {
        return "👋 *Привет, " + userName + "!*\n\n" +
                "Я бот-переводчик-тренажёр 🎓\n\n" +
                "Я показываю слово на английском, ты вводишь перевод на русском.\n" +
                "При ошибке слово вернётся — пока не выучишь! 💪\n\n" +
                "*Команды:*\n" +
                "🔹 /train — начать тренировку\n" +
                "🔹 /stats — моя статистика\n" +
                "🔹 /stop — остановить тренировку\n" +
                "🔹 /help — помощь";
    }

    private String getHelpMessage() {
        return "📖 *Как пользоваться:*\n\n" +
                "1. Введите /train — начнётся тренировка\n" +
                "2. Бот покажет слово на английском\n" +
                "3. Введите его перевод на русском\n" +
                "4. ✅ — правильно, идём дальше\n" +
                "   ❌ — неправильно, слово вернётся в очередь\n" +
                "5. Тренировка заканчивается когда все слова угаданы верно\n\n" +
                "*Пример:*\n" +
                "Бот: apple → Вы: яблоко → Бот: ✅\n\n" +
                "*Команды:*\n" +
                "/train — начать\n" +
                "/stats — статистика\n" +
                "/stop — выйти";
    }

    private void sendMessage(long chatId, String text) {
        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(chatId));
        msg.setText(text);
        msg.setParseMode("Markdown");
        try {
            execute(msg);
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка отправки: " + e.getMessage());
            try {
                SendMessage plain = new SendMessage();
                plain.setChatId(String.valueOf(chatId));
                plain.setText(text.replaceAll("[*_`#]", ""));
                execute(plain);
            } catch (TelegramApiException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override public String getBotUsername() { return BotConfig.BOT_USERNAME; }
    @Override public String getBotToken()    { return BotConfig.BOT_TOKEN; }
}
