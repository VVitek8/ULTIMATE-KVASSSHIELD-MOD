package com.example.emotemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, EmoteMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<PianoEntity>> PIANO =
            ENTITIES.register("piano", () -> EntityType.Builder.<PianoEntity>of(PianoEntity::new, MobCategory.MISC)
                    .sized(3.0f, 2.0f)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .noSave()
                    .build("piano"));
}
