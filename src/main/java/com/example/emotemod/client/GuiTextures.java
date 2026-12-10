package com.example.emotemod.client;

import com.example.emotemod.EmoteMod;
import com.example.emotemod.Outcome;
import net.minecraft.resources.ResourceLocation;

/** Пути к картинкам анимаций (assets/emotemod/textures/gui/...). */
public final class GuiTextures {
    private GuiTextures() { }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, path);
    }

    /** Все фоны, указатель, втулка и метка - в одном файле (раскладка в GuiLayout). */
    public static final ResourceLocation BACKGROUNDS = rl("textures/gui/backgrounds.png");

    /** Стрелка слот-машины (24x24, остриё ВВЕРХ), бегает под окнами барабанов. */
    public static final ResourceLocation SLOT_ARROW = rl("textures/gui/slot_arrow.png");

    private static final ResourceLocation[] ICONS = new ResourceLocation[Outcome.values().length];
    private static final ResourceLocation[] CASES = new ResourceLocation[Outcome.values().length];

    /** textures/gui/outcome/<id>.png */
    public static ResourceLocation icon(Outcome o) {
        ResourceLocation r = ICONS[o.ordinal()];
        if (r == null) {
            r = rl("textures/gui/outcome/" + o.id + ".png");
            ICONS[o.ordinal()] = r;
        }
        return r;
    }

    /** textures/gui/case/case_<green|blue|purple|red|yellow>.png (цвет задаёт редкость исхода) */
    public static ResourceLocation caseTex(Outcome o) {
        ResourceLocation r = CASES[o.ordinal()];
        if (r == null) {
            r = rl("textures/gui/case/case_" + o.rarity + ".png");
            CASES[o.ordinal()] = r;
        }
        return r;
    }
}
