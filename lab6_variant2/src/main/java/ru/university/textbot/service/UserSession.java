package ru.university.textbot.service;

public class UserSession {
    private final long userId;
    private final String userName;
    private QuizGame currentGame;
    private int correctAnswers;
    private int totalAnswers;
    private boolean inQuiz;

    public UserSession(long userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        this.correctAnswers = 0;
        this.totalAnswers = 0;
        this.inQuiz = false;
    }

    public void startNewGame(QuizGame game) {
        this.currentGame = game;
        this.inQuiz = true;
    }

    public void endGame() {
        this.currentGame = null;
        this.inQuiz = false;
    }

    public void addCorrectAnswer() {
        correctAnswers++;
        totalAnswers++;
    }

    public void addWrongAnswer() {
        totalAnswers++;
    }

    public long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public QuizGame getCurrentGame() { return currentGame; }
    public boolean isInQuiz() { return inQuiz; }
    public int getCorrectAnswers() { return correctAnswers; }
    public int getTotalAnswers() { return totalAnswers; }
    public int getTotalQuestions() { return currentGame != null ? currentGame.getTotalQuestions() : 0; }

    public double getSuccessRate() {
        return totalAnswers == 0 ? 0 : (double) correctAnswers / totalAnswers * 100;
    }
}