package ru.university.textbot.model;

/**
 * Вариант 2: Переводчик-тренажёр
 * Хранит пару: английское слово → перевод на русский.
 */
public class QuizQuestion {
    private final String englishWord;   // показывается пользователю
    private final String russianAnswer; // правильный ответ

    public QuizQuestion(String englishWord, String russianAnswer) {
        this.englishWord = englishWord.trim();
        this.russianAnswer = russianAnswer.trim().toLowerCase();
    }

    /** Проверяет ответ пользователя (без учёта регистра и пробелов) */
    public boolean isCorrect(String userAnswer) {
        return russianAnswer.equalsIgnoreCase(userAnswer.trim());
    }

    /** Вопрос, который видит пользователь */
    public String getQuestion() {
        return "📖 Переведите слово на русский:\n\n🔤 *" + englishWord + "*";
    }

    public String getEnglishWord()   { return englishWord; }
    public String getOriginalText()  { return russianAnswer; } // совместимость с SessionManager
}
