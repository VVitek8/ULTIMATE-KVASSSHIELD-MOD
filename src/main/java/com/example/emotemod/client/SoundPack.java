package com.example.emotemod.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import com.example.emotemod.EmoteMod;
import com.example.emotemod.Folders;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.PackSelectionConfig;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Превращает папку emotemod/sounds в авто-ресурспак:
 * копирует *.ogg в emotemod/.generated_pack/assets/emotemod/sounds и пишет sounds.json.
 */
public class SoundPack {
    private static Path packRoot() { return Folders.root().resolve(".generated_pack"); }

    public static void rebuild() {
        try {
            Path root = packRoot();
            Path soundsOut = root.resolve("assets").resolve(EmoteMod.MODID).resolve("sounds");
            Files.createDirectories(soundsOut);
            Files.writeString(root.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":34,\"description\":\"Emote Mod sounds folder\"}}");

            JsonObject json = new JsonObject();
            Set<String> keep = new HashSet<>();
            for (Path src : Folders.soundFiles()) {
                String name = Folders.soundName(src);
                if (name.isEmpty()) continue;
                try {
                    Files.copy(src, soundsOut.resolve(name + ".ogg"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    EmoteMod.LOGGER.warn("Cannot copy sound {}: {}", src, e.toString());
                    continue;
                }
                keep.add(name + ".ogg");
                JsonArray arr = new JsonArray();
                arr.add(EmoteMod.MODID + ":" + name);
                JsonObject ev = new JsonObject();
                ev.add("sounds", arr);
                json.add(name, ev);
            }

            try (Stream<Path> s = Files.list(soundsOut)) {
                s.filter(p -> !keep.contains(p.getFileName().toString())).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) { }
                });
            }
            Files.writeString(root.resolve("assets").resolve(EmoteMod.MODID).resolve("sounds.json"), json.toString());
            EmoteMod.LOGGER.info("emotemod: {} sounds in generated pack", keep.size());
        } catch (IOException e) {
            EmoteMod.LOGGER.error("Cannot build sound pack", e);
        }
    }

    public static void onAddPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        rebuild(); // до первой загрузки ресурсов

        PackLocationInfo info = new PackLocationInfo("emotemod_folder",
                Component.literal("Emote Mod (папка sounds)"), PackSource.BUILT_IN, Optional.empty());
        Pack pack = Pack.readMetaAndCreate(info,
                new PathPackResources.PathResourcesSupplier(packRoot()),
                PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }
}
