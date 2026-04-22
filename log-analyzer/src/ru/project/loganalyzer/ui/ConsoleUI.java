package ru.project.loganalyzer.ui;

import ru.project.loganalyzer.model.*;
import ru.project.loganalyzer.service.*;
import ru.project.loganalyzer.io.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ConsoleUI {
    private final Scanner scanner = new Scanner(System.in);
    private final LogReader reader = new LogReader();
    private final LogAnalyzer analyzer = new LogAnalyzer();
    private final ReportWriter writer = new ReportWriter();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private List<LogEntry> allLogs = new ArrayList<>();
    private LogFilter currentFilter = new LogFilter();

    public void start() {
        System.out.println("=== Анализатор логов приветствует вас! ===");
        System.out.print("Введите путь к файлу (.log или .zip): ");
        String path = scanner.nextLine();

        try {
            allLogs = reader.read(path);
            System.out.println("Успешно прочитано логов: " + allLogs.size());
            
            // Сразу генерируем отчет по ТЗ
            writer.writeReport("report.txt", allLogs, analyzer);
            System.out.println("Общий отчет сохранен в report.txt");

            runMenu();
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }

    private void runMenu() {
        while (true) {
            System.out.println("\n--- МЕНЮ ФИЛЬТРАЦИИ ---");
            System.out.println("1. Установить временной интервал (от и до)");
            System.out.println("2. Выбрать уровни логов (INFO, ERROR и т.д.)");
            System.out.println("3. Изменить порядок сортировки (ASC/DESC)");
            System.out.println("4. ПОКАЗАТЬ РЕЗУЛЬТАТ (применить фильтры)");
            System.out.println("5. Сбросить фильтры");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> setTimeFilter();
                case "2" -> setLevelFilter();
                case "3" -> setOrder();
                case "4" -> showFilteredLogs();
                case "5" -> {
                    currentFilter = new LogFilter();
                    System.out.println("Фильтры сброшены.");
                }
                case "0" -> {
                    System.out.println("Завершение работы...");
                    return;
                }
                default -> System.out.println("Неверный ввод.");
            }
        }
    }

    private void setTimeFilter() {
        try {
            System.out.print("Введите начало (ГГГГ-ММ-ДД чч:мм:сс): ");
            currentFilter.setFrom(LocalDateTime.parse(scanner.nextLine(), formatter));
            System.out.print("Введите конец (ГГГГ-ММ-ДД чч:мм:сс): ");
            currentFilter.setTo(LocalDateTime.parse(scanner.nextLine(), formatter));
        } catch (Exception e) {
            System.out.println("Ошибка формата даты. Используйте: 2024-01-01 10:00:00");
        }
    }

    private void setLevelFilter() {
        System.out.println("Введите уровни через запятую (например: ERROR, WARN):");
        String input = scanner.nextLine().toUpperCase();
        Set<LogLevel> levels = new HashSet<>();
        for (String s : input.split(",")) {
            try {
                levels.add(LogLevel.valueOf(s.trim()));
            } catch (IllegalArgumentException e) {
                System.out.println("Уровень " + s + " не найден и будет проигнорирован.");
            }
        }
        currentFilter.setLevels(levels);
    }

    private void setOrder() {
        System.out.print("Порядок: 1 - По возрастанию (ASC), 2 - По убыванию (DESC): ");
        String ord = scanner.nextLine();
        currentFilter.setOrder("2".equals(ord) ? LogFilter.Order.DESC : LogFilter.Order.ASC);
    }

    private void showFilteredLogs() {
        List<LogEntry> result = analyzer.applyFilter(allLogs, currentFilter);
        System.out.println("\n--- РЕЗУЛЬТАТ ФИЛЬТРАЦИИ ---");
        if (result.isEmpty()) {
            System.out.println("Ничего не найдено.");
        } else {
            result.forEach(System.out::println);
            System.out.println("--- Всего найдено: " + result.size() + " ---");
        }
    }
}
