package ru.university.textbot.service;

import ru.university.textbot.model.QuizQuestion;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private final Map<Long, UserSession> sessions;
    private final List<QuizQuestion> allQuestions;

    public SessionManager(List<QuizQuestion> questions) {
        this.sessions = new ConcurrentHashMap<>();
        this.allQuestions = new ArrayList<>(questions);
        System.out.println("📚 Создано " + allQuestions.size() + " вопросов для викторины");
    }

    public UserSession getSession(long userId, String userName) {
        return sessions.computeIfAbsent(userId, id -> new UserSession(id, userName));
    }

    public QuizGame startNewQuiz(long userId, String userName) {
        UserSession session = getSession(userId, userName);
        QuizGame newGame = new QuizGame(allQuestions);
        session.startNewGame(newGame);
        System.out.println("🎮 Пользователь " + userName + " начал викторину");
        return newGame;
    }

    public void endQuiz(long userId) {
        UserSession session = sessions.get(userId);
        if (session != null) {
            session.endGame();
            System.out.println("🛑 Пользователь " + session.getUserName() + " завершил викторину");
        }
    }

    public void recordAnswer(long userId, boolean correct) {
        UserSession session = sessions.get(userId);
        if (session != null) {
            if (correct) {
                session.addCorrectAnswer();
            } else {
                session.addWrongAnswer();
            }
        }
    }

    public String getStats(long userId) {
        UserSession session = sessions.get(userId);
        if (session == null || session.getTotalAnswers() == 0) {
            return "📊 Вы еще не отвечали на вопросы викторины!\nНачните игру с команды /quiz";
        }

        return String.format(
                "📊 **Статистика игрока** 📊\n\n" +
                        "👤 Игрок: %s\n" +
                        "✅ Правильных ответов: %d\n" +
                        "❌ Неправильных ответов: %d\n" +
                        "📈 Всего ответов: %d\n" +
                        "🎯 Точность: %.1f%%",
                session.getUserName(),
                session.getCorrectAnswers(),
                session.getTotalAnswers() - session.getCorrectAnswers(),
                session.getTotalAnswers(),
                session.getSuccessRate()
        );
    }
}