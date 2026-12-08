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
 * Игрок с ником "jabarababba" уменьшается так, что в приседе (ванильная высота 1.5)
 * ему самую малость не хватает, чтобы пролезть в проём высотой в 1 блок:
 * высота в приседе = 1.5 * SCALE = 1.02. Стоя он ростом ~1.22.
 * (Ползком/в позе плавания, 0.6 * SCALE, он пролезет - как и любой игрок.)
 * Ванильный атрибут scale (1.21+) масштабирует модель, хитбокс и камеру.
 */
@EventBusSubscriber(modid = EmoteMod.MODID)
public class SizeHandler {
    private static final String TARGET_NAME = "jabarababba";
    private static final double CROUCH_HEIGHT_VANILLA = 1.5;
    private static final double CROUCH_HEIGHT_WANTED = 1.02; // чуть больше 1 блока
    public static final double SCALE = CROUCH_HEIGHT_WANTED / CROUCH_HEIGHT_VANILLA; // = 0.68
    private static final ResourceLocation MOD_ID =
            ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "tiny_jaba");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        AttributeInstance scale = player.getAttribute(Attributes.SCALE);
        if (scale == null) return;

        // Пока действует эффект Jabarababba Simulator, постоянный модификатор снимаем (чтобы размеры не складывались)
        boolean isTarget = player.getGameProfile().getName().equals(TARGET_NAME)
                && !player.hasEffect(ModEffects.JABA_SIMULATOR);
        boolean has = scale.hasModifier(MOD_ID);

        if (isTarget && !has) {
            scale.addTransientModifier(new AttributeModifier(MOD_ID, SCALE - 1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else if (!isTarget && has) {
            scale.removeModifier(MOD_ID);
        }
    }
}
