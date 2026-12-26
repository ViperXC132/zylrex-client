package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

public class HeldDurabilityHud extends TextHud {

    public HeldDurabilityHud() {
        super("helddurability", "Held Durability", "Main-hand item durability", 468, "Sword 1234/1561");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        ItemStack stack = client.player.getMainHandStack();
        if (stack.isEmpty() || !stack.isDamageable()) return "";
        int max = stack.getMaxDamage();
        int left = max - stack.getDamage();
        String name = stack.getName().getString();
        if (name.length() > 12) name = name.substring(0, 11) + "...";
        return name + " " + left + "/" + max;
    }
}
