package com.example.emotemod.client;

import com.example.emotemod.Outcome;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Иконки исходов: обычные предметы Minecraft (никаких внешних картинок). */
public class OutcomeIcons {
    private static final ItemStack[] CACHE = new ItemStack[Outcome.values().length];

    public static ItemStack stack(Outcome o) {
        ItemStack s = CACHE[o.ordinal()];
        if (s == null) {
            Item item = switch (o) {
                case NOTHING -> Items.BARRIER;
                case SOUND -> Items.BELL;
                case EMOTE -> Items.ARMOR_STAND;
                case DEATH -> Items.WITHER_SKELETON_SKULL;
                case JABA -> Items.PLAYER_HEAD;
                case PIANO -> Items.NOTE_BLOCK;
            };
            s = new ItemStack(item);
            CACHE[o.ordinal()] = s;
        }
        return s;
    }
}
