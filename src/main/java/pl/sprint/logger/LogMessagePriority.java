package pl.sprint.logger;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Priority levels for log messages.
 */
public enum LogMessagePriority {
    Emergency(5),
    Error(4),
    Info(2),
    Debug(1);

    private static final Map<Integer, LogMessagePriority> BY_VALUE;

    static {
        Map<Integer, LogMessagePriority> map = new HashMap<>();
        for (LogMessagePriority priority : values()) {
            map.put(priority.intValue, priority);
        }
        BY_VALUE = Collections.unmodifiableMap(map);
    }

    private final int intValue;

    LogMessagePriority(int value) {
        this.intValue = value;
    }

    public int getValue() {
        return intValue;
    }

    public static LogMessagePriority forValue(int value) {
        return BY_VALUE.get(value);
    }
}
