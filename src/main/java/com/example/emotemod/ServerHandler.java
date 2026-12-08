package com.example.emotemod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

        boolean hasS = !Index.SOUNDS.isEmpty();
        boolean hasE = !Index.EMOTES.isEmpty();
        if (!hasS && !hasE) {
            player.displayClientMessage(Component.literal(
                    "emotemod: в моде нет ни звуков, ни эмоций (assets/emotemod/sounds и /emotes)"), true);
            return;
        }

        // Что-то одно: звук или эмоция (50/50, если есть и то и другое)
        boolean pickSound = hasS && (!hasE || player.getRandom().nextBoolean());

        if (pickSound) {
            String name = Index.SOUNDS.get(player.getRandom().nextInt(Index.SOUNDS.size()));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.BY_NAME.get(name).get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        } else {
            String name = Index.EMOTES.get(player.getRandom().nextInt(Index.EMOTES.size()));
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new EmotePayload(player.getId(), name));
        }
    }
}
