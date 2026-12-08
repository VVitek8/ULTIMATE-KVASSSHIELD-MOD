package com.example.emotemod.client;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.emotemod.EmoteMod;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Эмоции берутся из jar мода: assets/emotemod/emotes/<имя>.json. Читаются лениво, при первом показе. */
public class EmoteLibrary {
    private static final Map<String, KeyframeAnimation> CACHE = new HashMap<>();
    /** entityId -> позиция, где началась эмоция (для остановки при движении) */
    private static final Map<Integer, Vec3> ACTIVE = new HashMap<>();

    private static KeyframeAnimation get(String name) {
        if (CACHE.containsKey(name)) return CACHE.get(name);
        KeyframeAnimation anim = null;
        ResourceLocation id = ResourceLocation.tryBuild(EmoteMod.MODID, "emotes/" + name + ".json");
        if (id != null) {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(id);
            if (res.isPresent()) {
                try (InputStream in = res.get().open()) {
                    List<KeyframeAnimation> list = AnimBridge.load(in);
                    if (!list.isEmpty()) anim = list.get(0);
                } catch (Exception e) {
                    EmoteMod.LOGGER.error("emotemod: cannot load emote {}", name, e);
                }
            } else {
                EmoteMod.LOGGER.warn("emotemod: emote resource {} not found", id);
            }
        }
        CACHE.put(name, anim);
        return anim;
    }

    public static void play(int entityId, String name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity e = mc.level.getEntity(entityId);
        KeyframeAnimation anim = get(name);
        if (anim == null || !(e instanceof AbstractClientPlayer p)) return;
        AnimBridge.play(p, anim);
        ACTIVE.put(entityId, p.position());
    }

    /** Каждый клиентский тик: останавливаем эмоцию, если игрок пошёл/прыгнул/присел (иначе loop-эмоции шли бы вечно). */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { ACTIVE.clear(); return; }
        Iterator<Map.Entry<Integer, Vec3>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Vec3> en = it.next();
            Entity e = mc.level.getEntity(en.getKey());
            if (!(e instanceof AbstractClientPlayer p)) { it.remove(); continue; }
            Vec3 start = en.getValue();
            double dx = p.getX() - start.x, dz = p.getZ() - start.z, dy = p.getY() - start.y;
            if (dx * dx + dz * dz > 0.0625 || Math.abs(dy) > 0.5 || p.isShiftKeyDown()) {
                AnimBridge.stop(p);
                it.remove();
            }
        }
    }
}
