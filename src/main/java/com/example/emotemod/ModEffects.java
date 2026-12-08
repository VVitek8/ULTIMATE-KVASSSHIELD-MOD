package com.example.emotemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, EmoteMod.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> JABA_SIMULATOR =
            EFFECTS.register("jabarababba_simulator", JabaEffect::new);
}
