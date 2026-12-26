package com.zylrex.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.zylrex.ZylrexClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Versioned JSON config with atomic writes and automatic backup before migration.
 */
public final class ConfigManager {

    private static final int CURRENT_VERSION = 1;
    private static final String FILE_NAME = "zylrex.json";
    private static final String BACKUP_SUFFIX = ".bak";

    private final Path configPath;
    private final Path backupPath;
    private final Gson gson;
    private final ReentrantLock lock = new ReentrantLock();

    private JsonObject root = new JsonObject();

    public ConfigManager() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        this.configPath = configDir.resolve(FILE_NAME);
        this.backupPath = configDir.resolve(FILE_NAME + BACKUP_SUFFIX);
        this.gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    }

    public void load() {
        lock.lock();
        try {
            if (!Files.exists(configPath)) {
                root = createDefault();
                saveInternal();
                return;
            }

            String raw = Files.readString(configPath, StandardCharsets.UTF_8);
            JsonObject loaded = JsonParser.parseString(raw).getAsJsonObject();

            int version = loaded.has("version") ? loaded.get("version").getAsInt() : 0;
            if (version < CURRENT_VERSION) {
                if (Files.exists(configPath)) {
                    Files.copy(configPath, backupPath, StandardCopyOption.REPLACE_EXISTING);
                }
                root = migrate(loaded, version);
                saveInternal();
                ZylrexClient.LOGGER.info("Config migrated from v{} → v{}", version, CURRENT_VERSION);
            } else {
                root = loaded;
            }
        } catch (Exception e) {
            ZylrexClient.LOGGER.error("Failed to load config – using defaults and keeping backup", e);
            try {
                if (Files.exists(configPath)) {
                    Files.copy(configPath, backupPath, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException ignored) {
            }
            root = createDefault();
            try {
                saveInternal();
            } catch (IOException io) {
                ZylrexClient.LOGGER.error("Could not write default config", io);
            }
        } finally {
            lock.unlock();
        }
    }

    public void save() {
        lock.lock();
        try {
            saveInternal();
        } catch (IOException e) {
            ZylrexClient.LOGGER.error("Failed to save config", e);
        } finally {
            lock.unlock();
        }
    }

    private void saveInternal() throws IOException {
        root.addProperty("version", CURRENT_VERSION);
        Path temp = configPath.resolveSibling(FILE_NAME + ".tmp");
        String json = gson.toJson(root);
        Files.writeString(temp, json, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        Files.move(temp, configPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private JsonObject createDefault() {
        JsonObject o = new JsonObject();
        o.addProperty("version", CURRENT_VERSION);

        JsonObject ui = new JsonObject();
        ui.addProperty("accent", 0xFF6C5CE7);
        ui.addProperty("textScale", 1.0);
        ui.addProperty("highContrast", false);
        ui.addProperty("reducedMotion", false);
        ui.addProperty("colorblind", false);
        o.add("ui", ui);

        o.add("modules", new JsonObject());
        o.add("hud", new JsonObject());

        return o;
    }

    private JsonObject migrate(JsonObject old, int fromVersion) {
        old.addProperty("version", CURRENT_VERSION);
        if (!old.has("ui")) {
            JsonObject ui = new JsonObject();
            ui.addProperty("accent", 0xFF6C5CE7);
            old.add("ui", ui);
        }
        return old;
    }

    public Integer getInt(String path) {
        return getPrimitive(path, e -> e.getAsInt());
    }

    public Float getFloat(String path) {
        return getPrimitive(path, e -> e.getAsFloat());
    }

    public Boolean getBoolean(String path) {
        return getPrimitive(path, e -> e.getAsBoolean());
    }

    public String getString(String path) {
        return getPrimitive(path, e -> e.getAsString());
    }

    public void set(String path, Object value) {
        lock.lock();
        try {
            String[] parts = path.split("\\.");
            JsonObject current = root;
            for (int i = 0; i < parts.length - 1; i++) {
                if (!current.has(parts[i]) || !current.get(parts[i]).isJsonObject()) {
                    current.add(parts[i], new JsonObject());
                }
                current = current.getAsJsonObject(parts[i]);
            }
            String key = parts[parts.length - 1];
            if (value instanceof Number n) {
                current.addProperty(key, n);
            } else if (value instanceof Boolean b) {
                current.addProperty(key, b);
            } else if (value instanceof String s) {
                current.addProperty(key, s);
            } else if (value == null) {
                current.remove(key);
            }
        } finally {
            lock.unlock();
        }
    }

    private <T> T getPrimitive(String path, java.util.function.Function<com.google.gson.JsonElement, T> converter) {
        try {
            String[] parts = path.split("\\.");
            JsonObject current = root;
            for (int i = 0; i < parts.length - 1; i++) {
                if (!current.has(parts[i]) || !current.get(parts[i]).isJsonObject()) {
                    return null;
                }
                current = current.getAsJsonObject(parts[i]);
            }
            String key = parts[parts.length - 1];
            if (!current.has(key) || current.get(key).isJsonNull()) {
                return null;
            }
            return converter.apply(current.get(key));
        } catch (Exception e) {
            return null;
        }
    }

    public JsonObject getRoot() {
        return root;
    }
}
