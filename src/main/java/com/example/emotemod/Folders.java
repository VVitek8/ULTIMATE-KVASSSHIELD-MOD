package com.example.emotemod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import net.neoforged.fml.loading.FMLPaths;

/**
 * Папки мода (рядом с mods/, config/ ...):
 *   emotemod/sounds/  - *.ogg
 *   emotemod/emotes/  - *.json (формат Emotecraft)
 * Списки читаются заново при каждом нажатии кнопки на сервере.
 */
public class Folders {
    public static Path root() { return FMLPaths.GAMEDIR.get().resolve("emotemod"); }
    public static Path soundsDir() { return root().resolve("sounds"); }
    public static Path emotesDir() { return root().resolve("emotes"); }

    public static void ensure() {
        try {
            Files.createDirectories(soundsDir());
            Files.createDirectories(emotesDir());
            Path readme = root().resolve("README.txt");
            if (!Files.exists(readme)) {
                Files.writeString(readme,
                        "sounds/ - сюда кладёшь звуки в формате .ogg (Vorbis, лучше моно)\n"
                      + "emotes/ - сюда кладёшь эмоции в формате Emotecraft (.json)\n"
                      + "Добавил/удалил файлы -> в игре команда /emotemod reload (или перезапуск).\n"
                      + "На сервере список обновляется сам при каждом нажатии кнопки,\n"
                      + "но у КАЖДОГО игрока те же файлы должны лежать в его папке emotemod.\n");
            }
        } catch (IOException e) {
            EmoteMod.LOGGER.error("Cannot create emotemod folders", e);
        }
    }

    private static List<Path> list(Path dir, String ext) {
        List<Path> out = new ArrayList<>();
        if (!Files.isDirectory(dir)) return out;
        try (Stream<Path> s = Files.list(dir)) {
            s.filter(Files::isRegularFile)
             .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(ext))
             .sorted(Comparator.comparing(p -> p.getFileName().toString()))
             .forEach(out::add);
        } catch (IOException e) {
            EmoteMod.LOGGER.error("Cannot list {}", dir, e);
        }
        return out;
    }

    public static List<Path> soundFiles() { return list(soundsDir(), ".ogg"); }
    public static List<Path> emoteFiles() { return list(emotesDir(), ".json"); }

    private static String stripExt(String fileName) {
        int i = fileName.lastIndexOf('.');
        return i > 0 ? fileName.substring(0, i) : fileName;
    }

    /** Имя звука должно быть валидным ResourceLocation: a-z 0-9 . _ - */
    public static String soundName(Path p) {
        return stripExt(p.getFileName().toString()).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
    }

    public static String emoteName(Path p) {
        return stripExt(p.getFileName().toString());
    }

    public static List<String> soundNames() {
        return soundFiles().stream().map(Folders::soundName).filter(n -> !n.isEmpty()).distinct().toList();
    }

    public static List<String> emoteNames() {
        return emoteFiles().stream().map(Folders::emoteName).filter(n -> !n.isEmpty()).distinct().toList();
    }
}
