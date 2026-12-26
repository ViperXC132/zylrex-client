package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class ModConfigBridge {

    private static final Map<String, Function<Screen, Screen>> FACTORIES = new HashMap<>();
    private static boolean scanned;

    private ModConfigBridge() {}

    public static boolean hasConfigScreen(String modId) {
        ensureScan();
        if (FACTORIES.containsKey(modId)) return true;
        return tryModMenu(modId).isPresent();
    }

    public static void openConfig(MinecraftClient client, Screen parent, String modId) {
        ensureScan();
        Function<Screen, Screen> local = FACTORIES.get(modId);
        if (local != null) {
            client.setScreen(local.apply(parent));
            return;
        }
        Optional<Screen> modMenu = tryModMenu(modId).map(f -> f.apply(parent));
        if (modMenu.isPresent()) {
            client.setScreen(modMenu.get());
            return;
        }
        ZylrexClient.LOGGER.info("No config screen for mod {}", modId);
    }

    public static void register(String modId, Function<Screen, Screen> factory) {
        FACTORIES.put(modId, factory);
    }

    private static void ensureScan() {
        if (scanned) return;
        scanned = true;
        FACTORIES.put("zylrex", parent -> new SettingsScreen(parent));
        FACTORIES.put("zylrex-modules", parent -> new ModsScreen(parent));
    }

    @SuppressWarnings("unchecked")
    private static Optional<Function<Screen, Screen>> tryModMenu(String modId) {
        if (!FabricLoader.getInstance().isModLoaded("modmenu")) {
            return Optional.empty();
        }
        try {
            var containers = FabricLoader.getInstance()
                    .getEntrypointContainers("modmenu", Object.class);
            for (var c : containers) {
                if (!c.getProvider().getMetadata().getId().equals(modId)) continue;
                Object api = c.getEntrypoint();
                Method getFactory = findMethod(api.getClass(), "getModConfigScreenFactory");
                if (getFactory == null) continue;
                Object factory = getFactory.invoke(api);
                if (factory == null) continue;
                Method create = findMethod(factory.getClass(), "create", Screen.class);
                if (create == null) {
                    if (factory instanceof BiFunction<?, ?, ?>) {
                        return Optional.of(parent -> (Screen) ((BiFunction<MinecraftClient, Screen, Screen>) factory)
                                .apply(MinecraftClient.getInstance(), parent));
                    }
                    continue;
                }
                return Optional.of(parent -> {
                    try {
                        return (Screen) create.invoke(factory, parent);
                    } catch (Exception e) {
                        ZylrexClient.LOGGER.error("Failed to open config for {}", modId, e);
                        return parent;
                    }
                });
            }
        } catch (Throwable t) {
            ZylrexClient.LOGGER.debug("Mod Menu bridge: {}", t.toString());
        }
        return Optional.empty();
    }

    private static Method findMethod(Class<?> cl, String name, Class<?>... params) {
        try {
            return cl.getMethod(name, params);
        } catch (NoSuchMethodException e) {
            for (Method m : cl.getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == params.length) return m;
            }
            return null;
        }
    }
}
