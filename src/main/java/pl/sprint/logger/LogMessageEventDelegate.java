package pl.sprint.logger;

/**
 * Listener interface invoked when a log message is emitted.
 */
@FunctionalInterface
public interface LogMessageEventDelegate {
    void invoke(String logMessage);
}
