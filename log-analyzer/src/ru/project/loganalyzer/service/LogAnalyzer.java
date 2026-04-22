package ru.project.loganalyzer.service;

import ru.project.loganalyzer.model.LogEntry;
import ru.project.loganalyzer.model.LogFilter;
import ru.project.loganalyzer.model.LogLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogAnalyzer {

    // --- БЛОК 1: АНАЛИТИКА ДЛЯ ОТЧЕТА ---

    public long getTotalCount(List<LogEntry> logs) {
        return logs.size();
    }

    public Map<LogLevel, Long> getCountByLevels(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(LogEntry::getLevel, Collectors.counting()));
    }

    public Optional<LocalDateTime> getMinTimestamp(List<LogEntry> logs) {
        return logs.stream().map(LogEntry::getTimestamp).min(Comparator.naturalOrder());
    }

    public Optional<LocalDateTime> getMaxTimestamp(List<LogEntry> logs) {
        return logs.stream().map(LogEntry::getTimestamp).max(Comparator.naturalOrder());
    }

    public Map<LocalDate, Long> getGroupingByDays(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(log -> log.getTimestamp().toLocalDate(), Collectors.counting()));
    }

    public Optional<LocalDate> getMostErroneousDay(List<LogEntry> logs) {
        return logs.stream()
                .filter(log -> log.getLevel() == LogLevel.ERROR)
                .collect(Collectors.groupingBy(log -> log.getTimestamp().toLocalDate(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public Map<String, Long> getTopMessages(List<LogEntry> logs, int limit) {
        return logs.stream()
                .collect(Collectors.groupingBy(LogEntry::getMessage, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    // --- БЛОК 2: ПАЙПЛАЙН ФИЛЬТРАЦИИ (КОМБИНИРУЕМЫЙ) ---

    public List<LogEntry> applyFilter(List<LogEntry> logs, LogFilter filter) {
        Stream<LogEntry> stream = logs.stream();

        // Фильтр по начальной дате
        if (filter.getFrom() != null) {
            stream = stream.filter(log -> !log.getTimestamp().isBefore(filter.getFrom()));
        }

        // Фильтр по конечной дате
        if (filter.getTo() != null) {
            stream = stream.filter(log -> !log.getTimestamp().isAfter(filter.getTo()));
        }

        // Фильтр по уровням (может быть несколько: ERROR + WARN)
        if (filter.getLevels() != null && !filter.getLevels().isEmpty()) {
            stream = stream.filter(log -> filter.getLevels().contains(log.getLevel()));
        }

        // Сортировка
        Comparator<LogEntry> comparator = Comparator.comparing(LogEntry::getTimestamp);
        if (filter.getOrder() == LogFilter.Order.DESC) {
            comparator = comparator.reversed();
        }
        
        return stream.sorted(comparator).collect(Collectors.toList());
    }
}
