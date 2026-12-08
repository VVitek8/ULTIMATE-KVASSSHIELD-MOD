package com.example.emotemod;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

/** Исходы кнопки G. color - цвет "редкости" карточки (RGB). Шансы - в config/emotemod-common.toml. */
public enum Outcome {
    NOTHING("nothing", 0x4B69FF), // синий  - частое
    SOUND("sound", 0x4B69FF),
    EMOTE("emote", 0x3CC84A),     // зелёный
    DEATH("death", 0xEB4B4B),     // красный - редкое и злое
    JABA("jaba", 0x8847FF),       // фиолетовый
    PIANO("piano", 0x8847FF);

    public final String id;
    public final int color;

    Outcome(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public Component displayName() {
        return Component.translatable("emotemod.outcome." + id);
    }

    public static Outcome byIndex(int i) {
        Outcome[] v = values();
        return (i < 0 || i >= v.length) ? NOTHING : v[i];
    }

    private int weight() {
        return switch (this) {
            case NOTHING -> CommonConfig.W_NOTHING.get();
            case SOUND -> CommonConfig.W_SOUND.get();
            case EMOTE -> CommonConfig.W_EMOTE.get();
            case DEATH -> CommonConfig.W_DEATH.get();
            case JABA -> CommonConfig.W_JABA.get();
            case PIANO -> CommonConfig.W_PIANO.get();
        };
    }

    /** Взвешенный выбор. Звук/эмоция исключаются, если в моде нет файлов. */
    public static Outcome roll(RandomSource random) {
        Outcome[] v = values();
        int[] w = new int[v.length];
        int sum = 0;
        for (int i = 0; i < v.length; i++) {
            int x = v[i].weight();
            if (v[i] == SOUND && Index.SOUNDS.isEmpty()) x = 0;
            if (v[i] == EMOTE && Index.EMOTES.isEmpty()) x = 0;
            w[i] = x;
            sum += x;
        }
        if (sum <= 0) return NOTHING;
        int r = random.nextInt(sum);
        for (int i = 0; i < v.length; i++) {
            r -= w[i];
            if (r < 0) return v[i];
        }
        return NOTHING;
    }
}
