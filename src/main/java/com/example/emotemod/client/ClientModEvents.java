package com.example.emotemod.client;

import com.example.emotemod.EmoteMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = EmoteMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    public static final KeyMapping ACTION_KEY = new KeyMapping(
            "key.emotemod.action", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.emotemod");

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(ACTION_KEY);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            AnimBridge.registerLayer();
            EmoteLibrary.reload();
        });
    }

    @SubscribeEvent
    public static void onAddPacks(AddPackFindersEvent event) {
        SoundPack.onAddPacks(event);
    }
}
