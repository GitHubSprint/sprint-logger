package pl.sprint.logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggerTest {

    private static final String LOG_FILE = "loggertest";

    @TempDir
    Path tempDir;

    @Test
    void writesLogMessageToFile() throws IOException {
        Logger logger = Logger.getInstance();
        logger.setLogger(LogMessagePriority.Debug.getValue(), tempDir.toString(), LOG_FILE, 10_000_000L);

        logger.writeToLog("Test log message");

        Path logFile = tempDir.resolve(LOG_FILE + ".log");
        assertTrue(Files.exists(logFile));
        String content = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);
        assertTrue(content.contains("Test log message"));
    }

    @Test
    void filtersMessagesBelowConfiguredLogLevel() throws IOException {
        Logger logger = Logger.getInstance();
        logger.setLogger(LogMessagePriority.Error.getValue(), tempDir.toString(), LOG_FILE, 10_000_000L);

        logger.writeToLog("Ignored info", LogMessagePriority.Info);
        logger.writeToLog("Written error", LogMessagePriority.Error);

        Path logFile = tempDir.resolve(LOG_FILE + ".log");
        String content = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);
        assertFalse(content.contains("Ignored info"));
        assertTrue(content.contains("Written error"));
    }

    @Test
    void rollsOverLogFileWhenSizeExceeded() throws IOException {
        Logger logger = Logger.getInstance();
        logger.setLogger(LogMessagePriority.Debug.getValue(), tempDir.toString(), LOG_FILE, 10L);

        logger.writeToLog("First message exceeding limit");
        logger.writeToLog("Second message after rollover");

        Path logFile = tempDir.resolve(LOG_FILE + ".log");
        Path oldLogFile = tempDir.resolve(LOG_FILE + ".old");
        assertTrue(Files.exists(logFile));
        assertTrue(Files.exists(oldLogFile));

        String oldContent = new String(Files.readAllBytes(oldLogFile), StandardCharsets.UTF_8);
        String newContent = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);
        assertTrue(oldContent.contains("First message exceeding limit"));
        assertTrue(newContent.contains("Second message after rollover"));
    }

    @Test
    void mapsPriorityValuesCorrectly() {
        assertEquals(LogMessagePriority.Emergency, LogMessagePriority.forValue(5));
        assertEquals(LogMessagePriority.Error, LogMessagePriority.forValue(4));
        assertEquals(LogMessagePriority.Info, LogMessagePriority.forValue(2));
        assertEquals(LogMessagePriority.Debug, LogMessagePriority.forValue(1));
        assertNull(LogMessagePriority.forValue(99));
    }

    @Test
    void dispatchesNamedAndAnonymousEventListeners() {
        Event<LogMessageEventDelegate> event = new Event<>();
        List<String> received = new ArrayList<>();

        event.addListener("named", msg -> received.add("named:" + msg));
        event.addListener(msg -> received.add("anon:" + msg));
        event.listeners().forEach(listener -> listener.invoke("hello"));

        assertEquals(2, received.size());
        assertTrue(received.contains("named:hello"));
        assertTrue(received.contains("anon:hello"));

        event.removeListener("named");
        assertEquals(1, event.listeners().size());
    }
}
