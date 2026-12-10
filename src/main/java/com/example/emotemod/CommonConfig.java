package com.example.emotemod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/emotemod-common.toml (читает та сторона, где крутится сервер: хост/сервер). */
public class CommonConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue W_NOTHING, W_SOUND, W_EMOTE, W_DEATH, W_JABA, W_PIANO;
    public static final ModConfigSpec.IntValue JABA_SECONDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Относительные шансы исходов кнопки G (проценты = вес / сумма весов; удобно, чтобы сумма была 100). 0 = исход отключён.").push("weights");
        W_EMOTE = b.defineInRange("emote", 30, 0, 1000);
        W_SOUND = b.defineInRange("sound", 25, 0, 1000);
        W_PIANO = b.defineInRange("piano", 20, 0, 1000);
        W_JABA = b.defineInRange("jabarababbaSimulator", 10, 0, 1000);
        W_DEATH = b.defineInRange("death", 10, 0, 1000);
        W_NOTHING = b.defineInRange("nothing", 7, 0, 1000);
        b.pop();
        JABA_SECONDS = b.comment("Сколько секунд длится эффект Jabarababba Simulator")
                .defineInRange("jabarababbaSimulatorSeconds", 60, 1, 3600);
        SPEC = b.build();
    }
}
