package ru.project.loganalyzer.service;

import ru.project.loganalyzer.model.LogEntry;
import ru.project.loganalyzer.model.LogLevel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogParser {
    // В ТЗ указан формат с "T" и миллисекундами, но в примере "2024-01-01 10:00:00". 
    // Делаем форматтер под пример из ТЗ. Если что, его легко изменить.
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static LogEntry parse(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null; // Игнорируем пустые строки
        }

        try {
            // Разбиваем строку максимум на 4 части
            // parts[0] = "2024-01-01"
            // parts[1] = "10:00:00"
            // parts[2] = "INFO"
            // parts[3] = "User logged in"
            String[] parts = line.trim().split(" ", 4);

            if (parts.length < 4) {
                System.err.println("Неверный формат строки лога: " + line);
                return null;
            }

            // Склеиваем дату и время обратно через пробел для парсинга
            String dateTimeStr = parts[0] + " " + parts[1];
            LocalDateTime timestamp = LocalDateTime.parse(dateTimeStr, FORMATTER);
            
            LogLevel level = LogLevel.valueOf(parts[2].toUpperCase());
            String message = parts[3];

            return new LogEntry(timestamp, level, message);

        } catch (Exception e) {
            System.err.println("Ошибка при парсинге строки: " + line + " -> " + e.getMessage());
            return null;
        }
    }
}
