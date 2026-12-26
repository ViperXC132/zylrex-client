package com.zylrex;

import com.zylrex.config.ConfigManager;
import com.zylrex.core.EventBus;
import com.zylrex.core.ModuleRegistry;
import com.zylrex.ui.design.DesignSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Zylrex Client entry point.
 * Client-side only. All initialization is isolated and recoverable.
 */
@Environment(EnvType.CLIENT)
public final class ZylrexClient implements ClientModInitializer {

    public static final String MOD_ID = "zylrex";
    public static final String MOD_NAME = "Zylrex";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static ZylrexClient instance;

    private EventBus eventBus;
    private ModuleRegistry moduleRegistry;
    private ConfigManager configManager;
    private DesignSystem designSystem;

    private boolean initialized = false;
    private boolean safeMode = false;

    @Override
    public void onInitializeClient() {
        instance = this;
        LOGGER.info("Initializing {} v{}", MOD_NAME, VERSION);

        try {
            this.designSystem = new DesignSystem();
            this.eventBus = new EventBus();
            this.configManager = new ConfigManager();
            this.moduleRegistry = new ModuleRegistry(eventBus);

            configManager.load();
            moduleRegistry.registerDefaults();
            designSystem.applyFromConfig(configManager);

            initialized = true;
            LOGGER.info("{} ready", MOD_NAME);
        } catch (Throwable t) {
            LOGGER.error("Critical failure during initialization – entering safe mode", t);
            safeMode = true;
        }
    }

    public static ZylrexClient getInstance() {
        return instance;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public ModuleRegistry getModuleRegistry() {
        return moduleRegistry;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DesignSystem getDesignSystem() {
        return designSystem;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public boolean isSafeMode() {
        return safeMode;
    }
}
