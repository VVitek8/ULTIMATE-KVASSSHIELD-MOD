package com.example.emotemod.client;

import com.example.emotemod.ClientConfig;
import com.example.emotemod.EmoteMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Клиентская точка входа: клиентский конфиг + экран настроек (Mods -> Emote Mod -> Config). */
@Mod(value = EmoteMod.MODID, dist = Dist.CLIENT)
public class EmoteModClient {
    public EmoteModClient(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
