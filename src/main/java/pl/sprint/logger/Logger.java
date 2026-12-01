package pl.sprint.logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread-safe singleton file logger with size-based rollover and event notifications.
 *
 * <p>Usage example:
 * <pre>{@code
 * Logger.getInstance().setLogger(1, "logs/", "testLogger", 10_000_000L);
 * Logger.getInstance().writeToLog("String to log", LogMessagePriority.Info);
 * }</pre>
 */
public final class Logger {
    private static final String DEFAULT_LOG_FILE_PATH = "logs";
    private static final String DEFAULT_LOG_FILE_NAME = "sprintbot.ext.lib";
    private static final long DEFAULT_LOG_FILE_SIZE = 100_000_000L;
    private static final int DEFAULT_LOG_LEVEL = LogMessagePriority.Debug.getValue();
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private static final Logger INSTANCE = new Logger();
    private static final Event<LogMessageEventDelegate> LOG_MESSAGE_EVENT = new Event<>();

    private final Object writeLock = new Object();
    private long logFileSize = DEFAULT_LOG_FILE_SIZE;
    private String logFilePath = DEFAULT_LOG_FILE_PATH;
    private int logLevel = DEFAULT_LOG_LEVEL;
    private String logFileName = DEFAULT_LOG_FILE_NAME;

    private Logger() {
    }

    public static Logger getInstance() {
        return INSTANCE;
    }

    public static Event<LogMessageEventDelegate> getLogMessageEvent() {
        return LOG_MESSAGE_EVENT;
    }

    private static String getCurrentTimeStamp() {
        return LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }

    public void setLogger(String logFileName) {
        synchronized (writeLock) {
            this.logFileName = logFileName;
            ensureLogDirectoryExists();
        }
    }

    public void setLogger(int logLevel, String logFilePath, String logFileName, long logFileSize) {
        synchronized (writeLock) {
            this.logLevel = logLevel;
            this.logFilePath = logFilePath;
            this.logFileName = logFileName;
            this.logFileSize = logFileSize;
            ensureLogDirectoryExists();
        }
    }

    private void ensureLogDirectoryExists() {
        try {
            Files.createDirectories(Paths.get(logFilePath));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void writeToLog(String message) {
        writeToLog(message, LogMessagePriority.Info);
    }

    public void writeToLog(String message, LogMessagePriority priority) {
        String timestamp = getCurrentTimeStamp();
        for (LogMessageEventDelegate listener : LOG_MESSAGE_EVENT.listeners()) {
            listener.invoke(timestamp + "   " + message);
        }

        if (priority == null || priority.getValue() < logLevel) {
            return;
        }

        synchronized (writeLock) {
            Path logDir = Paths.get(logFilePath);
            Path logFile = logDir.resolve(logFileName + ".log");
            Path oldLogFile = logDir.resolve(logFileName + ".old");

            try {
                Files.createDirectories(logDir);

                if (Files.exists(logFile) && Files.size(logFile) > logFileSize) {
                    Files.move(logFile, oldLogFile, StandardCopyOption.REPLACE_EXISTING);
                }

                String entry = timestamp + " " + message + System.lineSeparator();
                Files.write(
                        logFile,
                        entry.getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * @deprecated Use {@link #writeToLog(String)} instead.
     */
    @Deprecated
    public void WriteToLog(String message) {
        writeToLog(message);
    }

    /**
     * @deprecated Use {@link #writeToLog(String, LogMessagePriority)} instead.
     */
    @Deprecated
    public void WriteToLog(String message, LogMessagePriority priority) {
        writeToLog(message, priority);
    }
}
