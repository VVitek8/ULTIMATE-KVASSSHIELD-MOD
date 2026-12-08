package com.example.emotemod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/emotemod-client.toml; в игре: Mods -> Emote Mod -> Config. */
public class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue ANIMATION_SPEED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ANIMATION_SPEED = b.comment("Скорость анимации прокрутки (1.0 = обычная, 3.0 = в три раза быстрее)")
                .defineInRange("animationSpeed", 1.0, 0.25, 20.0);
        SPEC = b.build();
    }
}
