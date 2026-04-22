package ru.project.loganalyzer.io;

import ru.project.loganalyzer.model.LogEntry;
import ru.project.loganalyzer.service.LogParser;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class LogReader {

    public List<LogEntry> read(String filePath) throws IOException {
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            throw new FileNotFoundException("Файл не найден: " + filePath);
        }

        if (filePath.endsWith(".zip")) {
            return readFromZip(path);
        } else {
            return readFromLogFile(path);
        }
    }

    // Чтение обычного .log файла
    private List<LogEntry> readFromLogFile(Path path) throws IOException {
        // Используем Files.lines для эффективного чтения
        try (Stream<String> lines = Files.lines(path)) {
            return lines
                .map(LogParser::parse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        }
    }

    // Чтение из ZIP-архива
    private List<LogEntry> readFromZip(Path zipPath) throws IOException {
        Path tempFile = null;
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;
            
            // Ищем первый файл с расширением .log
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory() && entry.getName().endsWith(".log")) {
                    // Создаем временный файл
                    tempFile = Files.createTempFile("log_analyzer_", ".tmp");
                    
                    // Копируем содержимое из архива во временный файл
                    Files.copy(zis, tempFile, StandardCopyOption.REPLACE_EXISTING);
                    break; 
                }
            }

            if (tempFile == null) {
                System.out.println("В архиве не найдено .log файлов.");
                return Collections.emptyList();
            }

            // Читаем уже из временного файла
            return readFromLogFile(tempFile);

        } finally {
            // Обязательно удаляем временный файл после чтения
            if (tempFile != null) {
                Files.deleteIfExists(tempFile);
            }
        }
    }
}
