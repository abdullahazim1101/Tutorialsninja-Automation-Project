package utils;

import io.qameta.allure.Allure;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class TestLogManager {

    private static final ThreadLocal<Path> CURRENT_LOG_PATH = new ThreadLocal<>();
    private static final ThreadLocal<BufferedWriter> CURRENT_LOG_WRITER = new ThreadLocal<>();
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TestLogManager() {
    }

    public static void start(String testDisplayName) {
        closeCurrentWriter();

        try {
            Path logDir = Paths.get("target", "test-logs");
            Files.createDirectories(logDir);

            String safeName = sanitize(testDisplayName);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
            Path logPath = logDir.resolve(safeName + "-" + timestamp + ".log");

            BufferedWriter writer = Files.newBufferedWriter(
                    logPath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

            CURRENT_LOG_PATH.set(logPath);
            CURRENT_LOG_WRITER.set(writer);
            info("Test log started for: " + testDisplayName);
        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize test log file", e);
        }
    }

    public static void info(String message) {
        write("INFO", message);
    }

    public static void warn(String message) {
        write("WARN", message);
    }

    public static void error(String message) {
        write("ERROR", message);
    }

    public static void error(Throwable throwable) {
        if (throwable == null) {
            return;
        }

        error("Exception: " + throwable.getClass().getSimpleName() + " - " + throwable.getMessage());
        for (StackTraceElement frame : throwable.getStackTrace()) {
            write("ERROR", "    at " + frame);
        }
    }

    public static void attachToAllure(String attachmentName) {
        closeCurrentWriter();

        Path logPath = CURRENT_LOG_PATH.get();
        if (logPath == null || !Files.exists(logPath)) {
            return;
        }

        try (InputStream in = Files.newInputStream(logPath)) {
            Allure.addAttachment(attachmentName, "text/plain", in, ".log");
        } catch (IOException e) {
            throw new RuntimeException("Unable to attach test log to Allure", e);
        } finally {
            CURRENT_LOG_PATH.remove();
        }
    }

    private static void write(String level, String message) {
        BufferedWriter writer = CURRENT_LOG_WRITER.get();
        if (writer == null) {
            return;
        }

        try {
            String timestamp = LocalDateTime.now().format(TS_FORMAT);
            writer.write("[" + timestamp + "] [" + level + "] " + message);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException("Unable to write to test log", e);
        }
    }

    private static void closeCurrentWriter() {
        BufferedWriter writer = CURRENT_LOG_WRITER.get();
        if (writer != null) {
            try {
                writer.flush();
                writer.close();
            } catch (IOException ignored) {
                // Ignore close exceptions; reporting should continue.
            }
        }

        CURRENT_LOG_WRITER.remove();
    }

    private static String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return "test";
        }

        return name
                .replaceAll("[^a-zA-Z0-9._-]", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_", "")
                .replaceAll("_$", "");
    }
}