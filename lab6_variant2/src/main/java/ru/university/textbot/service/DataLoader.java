package ru.university.textbot.service;

import ru.university.textbot.model.QuizQuestion;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Загружает словарь из файла words.txt.
 * Формат строки: english=русский
 * Пример: apple=яблоко
 */
public class DataLoader {

    public static List<QuizQuestion> loadQuestions(String filePath) {
        List<QuizQuestion> questions = new ArrayList<>();

        try (InputStream is = DataLoader.class.getClassLoader().getResourceAsStream(filePath);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {

            if (is == null) {
                System.err.println("❌ Файл не найден: " + filePath + ", использую встроенный словарь");
                return getDefaultQuestions();
            }

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    questions.add(new QuizQuestion(parts[0].trim(), parts[1].trim()));
                }
            }
            System.out.println("✅ Загружено " + questions.size() + " слов из файла");

        } catch (Exception e) {
            System.err.println("❌ Ошибка загрузки: " + e.getMessage());
            return getDefaultQuestions();
        }

        return questions.isEmpty() ? getDefaultQuestions() : questions;
    }

    private static List<QuizQuestion> getDefaultQuestions() {
        List<QuizQuestion> list = new ArrayList<>();
        list.add(new QuizQuestion("apple",      "яблоко"));
        list.add(new QuizQuestion("dog",        "собака"));
        list.add(new QuizQuestion("cat",        "кошка"));
        list.add(new QuizQuestion("house",      "дом"));
        list.add(new QuizQuestion("water",      "вода"));
        list.add(new QuizQuestion("sun",        "солнце"));
        list.add(new QuizQuestion("book",       "книга"));
        list.add(new QuizQuestion("table",      "стол"));
        list.add(new QuizQuestion("window",     "окно"));
        list.add(new QuizQuestion("friend",     "друг"));
        list.add(new QuizQuestion("school",     "школа"));
        list.add(new QuizQuestion("car",        "машина"));
        list.add(new QuizQuestion("tree",       "дерево"));
        list.add(new QuizQuestion("flower",     "цветок"));
        list.add(new QuizQuestion("sky",        "небо"));
        list.add(new QuizQuestion("night",      "ночь"));
        list.add(new QuizQuestion("morning",    "утро"));
        list.add(new QuizQuestion("bread",      "хлеб"));
        list.add(new QuizQuestion("city",       "город"));
        list.add(new QuizQuestion("computer",   "компьютер"));
        System.out.println("📚 Использован встроенный словарь: " + list.size() + " слов");
        return list;
    }
}
