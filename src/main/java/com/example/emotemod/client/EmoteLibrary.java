package com.example.emotemod.client;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.emotemod.EmoteMod;
import com.example.emotemod.Folders;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;

/** Эмоции, прочитанные из emotemod/emotes. Обновляется командой /emotemod reload. */
public class EmoteLibrary {
    private static final Map<String, KeyframeAnimation> EMOTES = new HashMap<>();

    public static synchronized void reload() {
        EMOTES.clear();
        for (Path file : Folders.emoteFiles()) {
            try {
                List<KeyframeAnimation> list = AnimBridge.load(file);
                if (!list.isEmpty()) {
                    EMOTES.put(Folders.emoteName(file), list.get(0));
                } else {
                    EmoteMod.LOGGER.warn("Emote file has no animations: {}", file);
                }
            } catch (Exception e) {
                EmoteMod.LOGGER.error("Cannot load emote {}", file, e);
            }
        }
        EmoteMod.LOGGER.info("emotemod: loaded {} emotes", EMOTES.size());
    }

    public static synchronized List<String> names() {
        return new ArrayList<>(EMOTES.keySet());
    }

    public static synchronized void play(int entityId, String name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity e = mc.level.getEntity(entityId);
        KeyframeAnimation anim = EMOTES.get(name);
        if (anim == null) {
            EmoteMod.LOGGER.warn("emotemod: no emote '{}' in local emotemod/emotes folder", name);
            return;
        }
        if (e instanceof AbstractClientPlayer p) {
            AnimBridge.play(p, anim);
        }
    }
}
