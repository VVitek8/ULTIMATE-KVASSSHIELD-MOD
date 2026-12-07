package com.example.emotemod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Игрок с ником "jabarababba" уменьшается до роста 1 блок.
 * Ванильный атрибут scale (1.21+) масштабирует модель, хитбокс и камеру.
 */
@EventBusSubscriber(modid = EmoteMod.MODID)
public class SizeHandler {
    private static final String TARGET_NAME = "jabarababba";
    private static final double SCALE = 1.0 / 1.8; // рост игрока 1.8 -> 1.0
    private static final ResourceLocation MOD_ID =
            ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "tiny_jaba");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        AttributeInstance scale = player.getAttribute(Attributes.SCALE);
        if (scale == null) return;

        boolean isTarget = player.getGameProfile().getName().equals(TARGET_NAME);
        boolean has = scale.hasModifier(MOD_ID);

        if (isTarget && !has) {
            scale.addTransientModifier(new AttributeModifier(MOD_ID, SCALE - 1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else if (!isTarget && has) {
            scale.removeModifier(MOD_ID);
        }
    }
}
