package com.example.emotemod;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

/**
 * Исходы кнопки G.
 * rarity ("крутость", как в Brawl Stars): green - редкий, blue - сверхредкий, purple - эпический,
 *   red - мифический, yellow - легендарный. От неё зависит: цвет кейса (case_<rarity>.png),
 *   заливка сектора колеса и фон ячейки слот-машины (color - цвет с кейсов).
 * Шансы - в config/emotemod-common.toml. Редкость тут задана вручную (по убыванию шанса по умолчанию).
 */
public enum Outcome {
    NOTHING("nothing", "yellow", 0xB5A734),
    SOUND("sound", "blue", 0x348CB5),
    EMOTE("emote", "green", 0x67B534),
    DEATH("death", "red", 0xB53443),
    JABA("jaba", "red", 0xB53443),
    PIANO("piano", "purple", 0x7934B5);

    public final String id;
    public final String rarity;
    public final int color;

    Outcome(String id, String rarity, int color) {
        this.id = id;
        this.rarity = rarity;
        this.color = color;
    }

    public Component rarityName() {
        return Component.translatable("emotemod.rarity." + rarity);
    }

    public Component displayName() {
        return Component.translatable("emotemod.outcome." + id);
    }

    public static Outcome byIndex(int i) {
        Outcome[] v = values();
        return (i < 0 || i >= v.length) ? NOTHING : v[i];
    }

    private int configWeight() {
        return switch (this) {
            case NOTHING -> CommonConfig.W_NOTHING.get();
            case SOUND -> CommonConfig.W_SOUND.get();
            case EMOTE -> CommonConfig.W_EMOTE.get();
            case DEATH -> CommonConfig.W_DEATH.get();
            case JABA -> CommonConfig.W_JABA.get();
            case PIANO -> CommonConfig.W_PIANO.get();
        };
    }

    /** Реальные веса: звук/эмоция обнуляются, если в моде нет файлов. */
    public static int[] effectiveWeights() {
        Outcome[] v = values();
        int[] w = new int[v.length];
        for (int i = 0; i < v.length; i++) {
            int x = v[i].configWeight();
            if (v[i] == SOUND && Index.SOUNDS.isEmpty()) x = 0;
            if (v[i] == EMOTE && Index.EMOTES.isEmpty()) x = 0;
            w[i] = x;
        }
        return w;
    }

    public static Outcome roll(int[] w, RandomSource random) {
        int sum = 0;
        for (int x : w) sum += x;
        if (sum <= 0) return NOTHING;
        int r = random.nextInt(sum);
        Outcome[] v = values();
        for (int i = 0; i < v.length; i++) {
            r -= w[i];
            if (r < 0) return v[i];
        }
        return NOTHING;
    }
}
