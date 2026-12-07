package com.example.emotemod.client;

import java.nio.file.Path;

import com.example.emotemod.EmoteMod;
import com.example.emotemod.Folders;
import com.example.emotemod.TriggerPayload;
import com.mojang.brigadier.Command;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = EmoteMod.MODID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (ClientModEvents.ACTION_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new TriggerPayload());
            }
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("emotemod")
                .then(Commands.literal("reload").executes(ctx -> {
                    EmoteLibrary.reload();
                    SoundPack.rebuild();
                    Minecraft.getInstance().reloadResourcePacks(); // как F3+T, подхватит новые звуки
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "emotemod: перечитываю папки (эмоции: " + EmoteLibrary.names().size()
                                    + ", звуки: " + Folders.soundNames().size() + ")"), false);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("list").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "Папка: " + Folders.root().toAbsolutePath()
                                    + "\nЗвуки: " + Folders.soundNames()
                                    + "\nЭмоции (загружены): " + EmoteLibrary.names()), false);
                    return Command.SINGLE_SUCCESS;
                })));
    }
}
