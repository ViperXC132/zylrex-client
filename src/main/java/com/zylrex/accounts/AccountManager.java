package com.zylrex.accounts;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.zylrex.ZylrexClient;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AccountManager {

    public record Account(String name, String uuid, String type, boolean expired) {}

    private final List<Account> accounts = new ArrayList<>();
    private String activeName;
    private String error;

    public void load() {
        accounts.clear();
        error = null;
        Path path = resolvePath();
        if (path == null || !Files.exists(path)) {
            error = "accounts.json not found (launcher path)";
            return;
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(raw);
            JsonArray arr;
            if (root.isJsonArray()) {
                arr = root.getAsJsonArray();
            } else if (root.isJsonObject() && root.getAsJsonObject().has("accounts")) {
                arr = root.getAsJsonObject().getAsJsonArray("accounts");
            } else {
                error = "Unrecognized accounts.json shape";
                return;
            }
            for (JsonElement el : arr) {
                if (!el.isJsonObject()) continue;
                JsonObject o = el.getAsJsonObject();
                String name = str(o, "name", "username", "displayName");
                String uuid = str(o, "uuid", "id");
                String type = str(o, "type", "accountType");
                if (type == null) type = "unknown";
                boolean expired = bool(o, "expired", "isExpired");
                if (name != null) accounts.add(new Account(name, uuid != null ? uuid : "", type, expired));
            }
            if (!accounts.isEmpty()) activeName = accounts.get(0).name();
        } catch (Exception e) {
            error = "Failed to read accounts.json";
            ZylrexClient.LOGGER.warn("Account load failed: {}", e.toString());
        }
    }

    private static Path resolvePath() {
        String appdata = System.getenv("APPDATA");
        if (appdata != null) return Path.of(appdata, "com.zylrex.launcher", "accounts.json");
        String home = System.getProperty("user.home");
        if (home != null) {
            Path p1 = Path.of(home, ".local", "share", "com.zylrex.launcher", "accounts.json");
            if (Files.exists(p1)) return p1;
            return Path.of(home, "com.zylrex.launcher", "accounts.json");
        }
        return null;
    }

    private static String str(JsonObject o, String... keys) {
        for (String k : keys) {
            if (o.has(k) && o.get(k).isJsonPrimitive()) return o.get(k).getAsString();
        }
        return null;
    }

    private static boolean bool(JsonObject o, String... keys) {
        for (String k : keys) {
            if (o.has(k) && o.get(k).isJsonPrimitive()) {
                try { return o.get(k).getAsBoolean(); } catch (Exception ignored) {}
            }
        }
        return false;
    }

    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }
    public String getActiveName() { return activeName; }
    public void setActiveName(String n) { this.activeName = n; }
    public String getError() { return error; }
}
