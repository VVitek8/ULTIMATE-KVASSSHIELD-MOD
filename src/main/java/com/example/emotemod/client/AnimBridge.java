package com.example.emotemod.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import com.example.emotemod.EmoteMod;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.gson.AnimationSerializing;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/**
 * ЕДИНСТВЕННЫЙ класс, который трогает API PlayerAnimator.
 * Если после обновления библиотеки что-то не компилируется - правки только здесь.
 */
public class AnimBridge {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "emote_layer");

    /** Вызывается один раз в FMLClientSetupEvent. */
    public static void registerLayer() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER_ID, 42, player -> new ModifierLayer<>());
    }

    /** Читает эмоцию Emotecraft (.json). */
    public static List<KeyframeAnimation> load(InputStream in) throws IOException {
        return AnimationSerializing.deserializeAnimation(in);
    }

    @SuppressWarnings("unchecked")
    private static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        return (ModifierLayer<IAnimation>) PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER_ID);
    }

    public static void play(AbstractClientPlayer player, KeyframeAnimation animation) {
        ModifierLayer<IAnimation> layer = layer(player);
        if (layer != null) layer.setAnimation(new KeyframeAnimationPlayer(animation));
    }

    public static void stop(AbstractClientPlayer player) {
        ModifierLayer<IAnimation> layer = layer(player);
        if (layer != null) layer.setAnimation(null);
    }
}
