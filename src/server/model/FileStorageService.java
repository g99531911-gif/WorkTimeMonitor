package server.model;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileStorageService {
    private static final String LOG_DIR = "employee_logs";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public FileStorageService() {
        File dir = new File(LOG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public synchronized void logEvent(String employeeName, String eventDescription) {
        String safeFileName = employeeName.replaceAll("[^a-zA-Zа-яА-Я0-9_\\-]", "_") + ".txt";
        File logFile = new File(LOG_DIR, safeFileName);
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String record = String.format("[%s] %s", timestamp, eventDescription);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            writer.write(record);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Ошибка записи в файл для " + employeeName + ": " + e.getMessage());
        }
    }
}
