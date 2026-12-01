package pl.sprint.logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe event dispatcher supporting named and anonymous listeners.
 */
public final class Event<T> {
    private final Map<String, T> namedListeners = new ConcurrentHashMap<>();
    private final List<T> anonymousListeners = new CopyOnWriteArrayList<>();

    public void addListener(String methodName, T namedEventHandlerMethod) {
        if (methodName != null && namedEventHandlerMethod != null) {
            namedListeners.putIfAbsent(methodName, namedEventHandlerMethod);
        }
    }

    public void removeListener(String methodName) {
        if (methodName != null) {
            namedListeners.remove(methodName);
        }
    }

    public void addListener(T unnamedEventHandlerMethod) {
        if (unnamedEventHandlerMethod != null) {
            anonymousListeners.add(unnamedEventHandlerMethod);
        }
    }

    public List<T> listeners() {
        List<T> allListeners = new ArrayList<>(namedListeners.size() + anonymousListeners.size());
        allListeners.addAll(namedListeners.values());
        allListeners.addAll(anonymousListeners);
        return Collections.unmodifiableList(allListeners);
    }
}
