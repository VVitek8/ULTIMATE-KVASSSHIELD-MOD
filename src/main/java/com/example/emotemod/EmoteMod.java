package com.example.emotemod;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(EmoteMod.MODID)
public class EmoteMod {
    public static final String MODID = "emotemod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EmoteMod(IEventBus modBus) {
        Folders.ensure();
        modBus.addListener(Network::register);
    }
}
