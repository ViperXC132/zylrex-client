package com.zylrex.core;

import com.zylrex.ZylrexClient;
import com.zylrex.modules.CustomCrosshairModule;
import com.zylrex.modules.FreelookModule;
import com.zylrex.modules.FullbrightModule;
import com.zylrex.modules.ToggleSprintModule;
import com.zylrex.modules.WaypointsModule;
import com.zylrex.modules.ZoomModule;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Central registry for all built-in client modules. */
public final class ModuleRegistry {

    private final EventBus eventBus;
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private boolean defaultsRegistered;

    public ModuleRegistry(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void register(Module module) {
        if (module == null) return;
        if (modules.containsKey(module.getId())) {
            ZylrexClient.LOGGER.warn("Module id '{}' already registered – skipping", module.getId());
            return;
        }
        modules.put(module.getId(), module);
    }

    /** Registers the actual feature implementations exactly once. */
    public void registerDefaults() {
        if (defaultsRegistered) return;
        defaultsRegistered = true;

        register(new FullbrightModule());
        register(new ZoomModule());
        register(new CustomCrosshairModule());
        register(new FreelookModule());
        register(new ToggleSprintModule());
        register(new WaypointsModule());

        ZylrexClient.LOGGER.info("Registered {} built-in modules", modules.size());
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
            if (!module.isEnabled()) continue;
            try {
                module.onTick();
            } catch (Throwable t) {
                module.handleCrash(t);
            }
        }
    }

    public int size() {
        return modules.size();
    }
}
