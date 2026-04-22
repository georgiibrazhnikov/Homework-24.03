package ru.project.loganalyzer.io;

import ru.project.loganalyzer.model.LogEntry;
import ru.project.loganalyzer.service.LogAnalyzer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ReportWriter {

    public void writeReport(String fileName, List<LogEntry> logs, LogAnalyzer analyzer) throws IOException {
        // Используем try-with-resources для автоматического закрытия потока
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(fileName, StandardCharsets.UTF_8)))) {
            
            writer.println("=== ОТЧЕТ ПО АНАЛИЗУ ЛОГОВ ===");
            writer.println();

            // 1. Общее количество
            writer.println("Общее количество логов: " + analyzer.getTotalCount(logs));
            writer.println();

            // 2. Количество по уровням
            writer.println("Количество по уровням:");
            analyzer.getCountByLevels(logs).forEach((level, count) -> 
                writer.printf("- %s: %d%n", level, count)
            );
            writer.println();

            // 3. Промежуток времени
            writer.println("Временной промежуток:");
            analyzer.getMinTimestamp(logs).ifPresentOrElse(
                start -> writer.println("1. Старт: " + start),
                () -> writer.println("1. Старт: нет данных")
            );
            analyzer.getMaxTimestamp(logs).ifPresentOrElse(
                end -> writer.println("2. Конец: " + end),
                () -> writer.println("2. Конец: нет данных")
            );
            writer.println();

            // 4. Группировка по дням
            writer.println("Группировка по дням:");
            analyzer.getGroupingByDays(logs).entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .forEach(entry -> writer.printf("- %s: %d%n", entry.getKey(), entry.getValue()));
            writer.println();

            // 5. Самый "ошибочный" день
            writer.print("Самый \"ошибочный\" день: ");
            analyzer.getMostErroneousDay(logs).ifPresentOrElse(
                writer::println,
                () -> writer.println("ошибок не найдено")
            );
            writer.println();

            // 6. Топ сообщений
            writer.println("Топ сообщений:");
            analyzer.getTopMessages(logs, 5).forEach((msg, count) -> 
                writer.printf("- %s — %d%n", msg, count)
            );

            writer.println();
            writer.println("=== КОНЕЦ ОТЧЕТА ===");
        }
    }
}
