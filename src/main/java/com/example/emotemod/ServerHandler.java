package com.example.emotemod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ServerHandler {
    private static final int COOLDOWN_TICKS = 20;
    private static final Map<UUID, Long> LAST_USE = new HashMap<>();

    public static void onTrigger(TriggerPayload payload, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;

        long now = player.level().getGameTime();
        Long last = LAST_USE.get(player.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) return;
        LAST_USE.put(player.getUUID(), now);

        // Папки читаем заново каждый раз -> файлы можно менять "на лету"
        List<String> sounds = Folders.soundNames();
        List<String> emotes = Folders.emoteNames();
        boolean hasS = !sounds.isEmpty();
        boolean hasE = !emotes.isEmpty();

        if (!hasS && !hasE) {
            player.displayClientMessage(Component.literal("emotemod: папки sounds/ и emotes/ пусты"), true);
            return;
        }

        // Что-то одно: звук или эмоция (50/50, если есть и то и другое)
        boolean pickSound = hasS && (!hasE || player.getRandom().nextBoolean());

        if (pickSound) {
            String name = sounds.get(player.getRandom().nextInt(sounds.size()));
            // Незарегистрированное SoundEvent уходит клиентам "прямым" holder'ом;
            // сам звук клиент берёт из своей папки emotemod/sounds
            SoundEvent event = SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, name));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    event, SoundSource.PLAYERS, 1.0f, 1.0f);
        } else {
            String name = emotes.get(player.getRandom().nextInt(emotes.size()));
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new EmotePayload(player.getId(), name));
        }
    }
}
