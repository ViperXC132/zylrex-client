package com.zylrex.core;

import com.zylrex.ZylrexClient;

/**
 * Base class for every feature.
 * A new feature = one class extending this + registration.
 */
public abstract class Module {

    private final String id;
    private final String name;
    private final String description;
    private final Category category;

    private boolean enabled;
    private boolean crashed;

    protected Module(String id, String name, String description, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = false;
        this.crashed = false;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final String getDescription() {
        return description;
    }

    public final Category getCategory() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled && !crashed;
    }

    public final boolean isCrashed() {
        return crashed;
    }

    public final void setEnabled(boolean enabled) {
        if (this.crashed) {
            return;
        }
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        try {
            if (enabled) {
                onEnable();
            } else {
                onDisable();
            }
        } catch (Throwable t) {
            handleCrash(t);
        }
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onTick() {
    }

    protected final void handleCrash(Throwable t) {
        this.crashed = true;
        this.enabled = false;
        ZylrexClient.LOGGER.error("Module '{}' crashed and has been disabled", name, t);
    }

    public enum Category {
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        RENDER("Render"),
        PLAYER("Player"),
        WORLD("World"),
        MISC("Misc"),
        HUD("HUD");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
