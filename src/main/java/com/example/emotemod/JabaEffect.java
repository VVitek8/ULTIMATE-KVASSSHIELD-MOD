package com.example.emotemod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Эффект "Jabarababba Simulator": тот же размер, что у игрока jabarababba. */
public class JabaEffect extends MobEffect {
    public JabaEffect() {
        super(MobEffectCategory.NEUTRAL, 0xC9A66B);
        addAttributeModifier(Attributes.SCALE,
                ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "jaba_simulator_scale"),
                SizeHandler.SCALE - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }
}
