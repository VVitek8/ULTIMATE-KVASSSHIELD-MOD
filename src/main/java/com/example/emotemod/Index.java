package com.example.emotemod;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Списки звуков/эмоций, сгенерированные Gradle'ом при сборке (одинаковы у всех, у кого тот же jar). */
public class Index {
    public static final List<String> SOUNDS = read("/META-INF/emotemod/sounds.txt");
    public static final List<String> EMOTES = read("/META-INF/emotemod/emotes.txt");

    private static List<String> read(String path) {
        try (InputStream in = Index.class.getResourceAsStream(path)) {
            if (in == null) {
                EmoteMod.LOGGER.warn("emotemod: index {} not found (was the project built with Gradle?)", path);
                return List.of();
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .map(String::trim).filter(s -> !s.isEmpty()).toList();
        } catch (IOException e) {
            EmoteMod.LOGGER.error("emotemod: cannot read {}", path, e);
            return List.of();
        }
    }
}
