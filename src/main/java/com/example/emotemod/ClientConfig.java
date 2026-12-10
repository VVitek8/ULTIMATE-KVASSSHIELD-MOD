package com.example.emotemod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/emotemod-client.toml; в игре: Mods -> Emote Mod -> Config. */
public class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue ANIMATION_SPEED;
    public static final ModConfigSpec.EnumValue<AnimationPosition> POSITION;
    public static final ModConfigSpec.BooleanValue SHOW_CASE_ICONS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ANIMATION_SPEED = b.comment("Скорость анимации прокрутки (1.0 = обычная, 3.0 = в три раза быстрее)")
                .defineInRange("animationSpeed", 1.0, 0.25, 20.0);
        POSITION = b.comment("Где показывать анимацию: LEFT (слева), CENTER (по центру), RIGHT (справа)")
                .defineEnum("animationPosition", AnimationPosition.CENTER);
        SHOW_CASE_ICONS = b.comment("Показывать иконки исходов поверх кейсов в рулетке")
                .define("showCaseIcons", true);
        SPEC = b.build();
    }
}
