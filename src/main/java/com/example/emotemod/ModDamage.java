package com.example.emotemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

/** Свои типы урона (data/emotemod/damage_type/*.json): от них зависят сообщения о смерти (lang: death.attack.*). */
public class ModDamage {
    public static final ResourceKey<DamageType> PIANO = key("piano");
    public static final ResourceKey<DamageType> JACKPOT = key("jackpot");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, name));
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
    }
}
