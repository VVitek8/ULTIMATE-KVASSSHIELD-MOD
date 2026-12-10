package com.example.emotemod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Поток: G -> сервер выбирает исход -> клиенту уходит RollPayload (анимация) ->
 * клиент по окончании шлёт RollDonePayload -> сервер применяет исход.
 * Если клиент не ответил за TIMEOUT_TICKS, исход применяется сам (чтобы нельзя было "увернуться").
 */
@EventBusSubscriber(modid = EmoteMod.MODID)
public class ServerHandler {
    private static final int COOLDOWN_TICKS = 20;
    private static final int TIMEOUT_TICKS = 600; // 30 секунд

    private record Pending(Outcome outcome, int deadline) { }

    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Map<UUID, Long> LAST_USE = new HashMap<>();

    public static void onTrigger(TriggerPayload payload, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        if (PENDING.containsKey(player.getUUID())) return;

        long now = player.level().getGameTime();
        Long last = LAST_USE.get(player.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) return;
        LAST_USE.put(player.getUUID(), now);

        int[] weights = Outcome.effectiveWeights();
        Outcome outcome = Outcome.roll(weights, player.getRandom());
        PENDING.put(player.getUUID(), new Pending(outcome, player.server.getTickCount() + TIMEOUT_TICKS));
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (int w : weights) list.add(w);
        PacketDistributor.sendToPlayer(player, new RollPayload(outcome.ordinal(), list));
    }

    public static void onRollDone(RollDonePayload payload, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        Pending pending = PENDING.remove(player.getUUID());
        if (pending != null) OutcomeActions.apply(player, pending.outcome());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();
        Iterator<Map.Entry<UUID, Pending>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Pending> en = it.next();
            if (now >= en.getValue().deadline()) {
                it.remove();
                ServerPlayer sp = server.getPlayerList().getPlayer(en.getKey());
                if (sp != null) OutcomeActions.apply(sp, en.getValue().outcome());
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.getEntity().getUUID());
    }
}
