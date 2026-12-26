package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCountHud extends TextHud {

    private final Item item;
    private final String label;

    public ItemCountHud(String id, String name, String label, Item item, float y) {
        super(id, name, "Count of " + label + " in inventory", y, label + " x64");
        this.item = item;
        this.label = label;
    }

    public static ItemCountHud totems() {
        return new ItemCountHud("totems", "Totems", "Totem", Items.TOTEM_OF_UNDYING, 628);
    }

    public static ItemCountHud pearls() {
        return new ItemCountHud("pearls", "Pearls", "Pearl", Items.ENDER_PEARL, 644);
    }

    public static ItemCountHud arrows() {
        return new ItemCountHud("arrows", "Arrows", "Arrows", Items.ARROW, 660);
    }

    public static ItemCountHud xpBottles() {
        return new ItemCountHud("xpbottles", "XP Bottles", "XP bottle", Items.EXPERIENCE_BOTTLE, 676);
    }

    public static ItemCountHud goldenApples() {
        return new ItemCountHud("gapples", "Golden Apples", "Gapple", Items.GOLDEN_APPLE, 692);
    }

    public static ItemCountHud crystals() {
        return new ItemCountHud("crystals", "Crystals", "Crystal", Items.END_CRYSTAL, 708);
    }

    public static ItemCountHud obsidian() {
        return new ItemCountHud("obsidian", "Obsidian", "Obsidian", Items.OBSIDIAN, 724);
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        int count = 0;
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            ItemStack s = client.player.getInventory().getStack(i);
            if (s.isOf(item)) count += s.getCount();
        }
        ItemStack off = client.player.getOffHandStack();
        if (off.isOf(item)) count += off.getCount();
        return label + " x" + count;
    }
}
