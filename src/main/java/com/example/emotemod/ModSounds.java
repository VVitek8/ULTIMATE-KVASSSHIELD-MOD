package com.example.emotemod;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Регистрирует по SoundEvent на каждый .ogg из assets/emotemod/sounds (список берётся из Index). */
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, EmoteMod.MODID);

    public static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> BY_NAME = new LinkedHashMap<>();

    static {
        for (String name : Index.SOUNDS) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, name))));
        }
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
