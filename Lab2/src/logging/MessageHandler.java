package logging;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MessageHandler {
    private final Path logFile;
    private BufferedWriter writer;
    private int errorCount;

    public MessageHandler(Path logFile) {
        this.logFile = logFile;
    }

    public void open() {
        try {
            Path parent = logFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            writer = Files.newBufferedWriter(logFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            writer = null;
            error("Не удалось открыть лог-файл " + logFile, e);
        }
    }

    public void info(String message) {
        if (writer == null) {
            error("Попытка записи при закрытом логе: " + message, null);
            return;
        }
        try {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            error("Ошибка записи в лог: " + message, e);
        }
    }

    public void error(String message, Throwable throwable) {
        errorCount++;
        StringBuilder line = new StringBuilder();
        line.append("ERROR [").append(errorCount).append("]: ").append(message);
        if (throwable != null) {
            line.append(" (").append(throwable.getClass().getSimpleName());
            if (throwable.getMessage() != null) {
                line.append(": ").append(throwable.getMessage());
            }
            line.append(")");
        }
        String text = line.toString();
        System.err.println(text);
        if (writer == null) {
            return;
        }
        try {
            writer.write(text);
            writer.newLine();
        } catch (IOException ignored) {
            errorCount++;
        }
    }

    public void close() {
        if (writer == null) {
            return;
        }
        try {
            writer.flush();
            writer.close();
        } catch (IOException e) {
            errorCount++;
            System.err.println("ERROR: не удалось закрыть лог " + logFile + " (" + e.getMessage() + ")");
        } finally {
            writer = null;
        }
    }

    public int getErrorCount() {
        return errorCount;
    }

    public Path getLogFile() {
        return logFile;
    }
}
