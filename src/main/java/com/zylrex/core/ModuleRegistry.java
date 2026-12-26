package com.zylrex.core;

import com.zylrex.ZylrexClient;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Central registry. New feature = one Module subclass + register() call.
 */
public final class ModuleRegistry {

    private final EventBus eventBus;
    private final Map<String, Module> modules = new LinkedHashMap<>();

    public ModuleRegistry(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void register(Module module) {
        if (modules.containsKey(module.getId())) {
            ZylrexClient.LOGGER.warn("Module id '{}' already registered – skipping", module.getId());
            return;
        }
        modules.put(module.getId(), module);
    }

    public void registerDefaults() {
        ZylrexClient.LOGGER.debug("Module registry ready ({} modules)", modules.size());
    }

    public Optional<Module> get(String id) {
        return Optional.ofNullable(modules.get(id));
    }

    public Collection<Module> getAll() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public Collection<Module> getByCategory(Module.Category category) {
        return modules.values().stream()
                .filter(m -> m.getCategory() == category)
                .toList();
    }

    public void tickAll() {
        for (Module module : modules.values()) {
            if (module.isEnabled()) {
                try {
                    module.onTick();
                } catch (Throwable t) {
                    module.handleCrash(t);
                }
            }
        }
    }

    public int size() {
        return modules.size();
    }
}
