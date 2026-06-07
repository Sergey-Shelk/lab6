package ru.university.textbot.service;

import ru.university.textbot.model.QuizQuestion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Вариант 2: Переводчик-тренажёр.
 *
 * Структуры данных (по заданию):
 *   - HashMap<слово, перевод>  — словарь всех слов
 *   - List / Queue             — очередь слов для текущей сессии
 *     (при ошибке слово возвращается в конец очереди)
 */
public class QuizGame {

    // HashMap: английское слово → QuizQuestion (содержит перевод)
    private final Map<String, QuizQuestion> dictionary = new HashMap<>();

    // List-очередь слов текущей сессии (LinkedList реализует Queue)
    private final Queue<QuizQuestion> wordQueue = new LinkedList<>();

    private QuizQuestion currentQuestion;
    private boolean active;

    // Счётчики для текущей сессии
    private int totalShown;      // сколько уникальных слов показано
    private int totalWords;      // всего уникальных слов

    public QuizGame(List<QuizQuestion> allQuestions) {
        // Заполняем словарь HashMap
        for (QuizQuestion q : allQuestions) {
            dictionary.put(q.getEnglishWord(), q);
        }
        // Заполняем очередь
        wordQueue.addAll(allQuestions);
        this.totalWords = allQuestions.size();
        this.totalShown = 0;
        this.active = !wordQueue.isEmpty();
    }

    /** Берёт следующее слово из очереди */
    public QuizQuestion getNextQuestion() {
        if (wordQueue.isEmpty()) {
            active = false;
            return null;
        }
        currentQuestion = wordQueue.poll();
        totalShown++;
        return currentQuestion;
    }

    /** Проверяет ответ. Если неверно — возвращает слово в конец очереди. */
    public boolean checkAnswer(String userAnswer) {
        if (currentQuestion == null) return false;
        boolean correct = currentQuestion.isCorrect(userAnswer);
        if (!correct) {
            // Слово повторяется при ошибке — добавляем обратно в очередь
            wordQueue.offer(currentQuestion);
        }
        return correct;
    }

    public QuizQuestion getCurrentQuestion() { return currentQuestion; }
    public boolean isActive()               { return active && (!wordQueue.isEmpty() || currentQuestion != null); }
    public int getRemainingQuestions()      { return wordQueue.size(); }
    public int getTotalQuestions()          { return totalWords; }
}
