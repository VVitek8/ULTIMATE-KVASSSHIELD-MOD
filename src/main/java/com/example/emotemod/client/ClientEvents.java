package com.example.emotemod.client;

import com.example.emotemod.EmoteMod;
import com.example.emotemod.TriggerPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = EmoteMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (ClientModEvents.ACTION_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null && !RollOverlay.isActive()) {
                PacketDistributor.sendToServer(new TriggerPayload());
            }
        }
        RollOverlay.tick();
        EmoteLibrary.tick();
    }
}
