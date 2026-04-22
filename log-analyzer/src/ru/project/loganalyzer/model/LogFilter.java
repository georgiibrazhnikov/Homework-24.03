package ru.project.loganalyzer.model;

import java.time.LocalDateTime;
import java.util.Set;

public class LogFilter {
    public enum Order { ASC, DESC }

    private LocalDateTime from;
    private LocalDateTime to;
    private Set<LogLevel> levels;
    private Order order = Order.ASC;

    // Геттеры и сеттеры
    public LocalDateTime getFrom() { return from; }
    public void setFrom(LocalDateTime from) { this.from = from; }

    public LocalDateTime getTo() { return to; }
    public void setTo(LocalDateTime to) { this.to = to; }

    public Set<LogLevel> getLevels() { return levels; }
    public void setLevels(Set<LogLevel> levels) { this.levels = levels; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}
