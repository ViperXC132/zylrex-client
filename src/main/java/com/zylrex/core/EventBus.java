package com.zylrex.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Lightweight, type-safe event bus.
 * Listeners are isolated – an exception in one never kills others.
 */
public final class EventBus {

    private final Map<Class<?>, List<Consumer<?>>> listeners = new ConcurrentHashMap<>();

    public <T> void subscribe(Class<T> eventType, Consumer<T> listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    public <T> void unsubscribe(Class<T> eventType, Consumer<T> listener) {
        List<Consumer<?>> list = listeners.get(eventType);
        if (list != null) {
            list.remove(listener);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> void post(T event) {
        List<Consumer<?>> list = listeners.get(event.getClass());
        if (list == null || list.isEmpty()) {
            return;
        }

        List<Consumer<?>> snapshot = new ArrayList<>(list);
        for (Consumer<?> raw : snapshot) {
            try {
                ((Consumer<T>) raw).accept(event);
            } catch (Throwable t) {
                com.zylrex.ZylrexClient.LOGGER.error(
                        "Event listener failed for {}", event.getClass().getSimpleName(), t);
            }
        }
    }

    public void clear() {
        listeners.clear();
    }
}
