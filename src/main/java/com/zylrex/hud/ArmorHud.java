package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHud extends HudElement {

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorHud() {
        super("armor", "Armor", "Armor pieces with durability");
        setPosition(4, 140);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null) return;
        float px = getX(), py = getY();
        int i = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = client.player.getEquippedStack(slot);
            float iy = py + i * 18;
            if (hasBackground()) {
                Button.fillRound(ctx, px, iy, 40, 16, 3, DesignSystem.withAlpha(ds.panel, 0.7f));
            }
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, (int) px + 1, (int) iy);
                if (stack.isDamageable()) {
                    float pct = 1f - (float) stack.getDamage() / stack.getMaxDamage();
                    int barCol = pct < 0.15f ? ds.error : (pct < 0.35f ? ds.warning : ds.success);
                    int barW = (int) (20 * pct);
                    ctx.fill((int) px + 18, (int) iy + 12, (int) px + 18 + barW, (int) iy + 14, barCol);
                }
            }
            i++;
        }
    }

    @Override
    public float getWidth(MinecraftClient client) { return 42; }

    @Override
    public float getHeight(MinecraftClient client) { return 18 * 4; }
}
