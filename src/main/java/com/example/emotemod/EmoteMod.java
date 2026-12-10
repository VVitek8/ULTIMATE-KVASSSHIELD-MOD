package com.example.emotemod;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(EmoteMod.MODID)
public class EmoteMod {
    public static final String MODID = "emotemod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EmoteMod(IEventBus modBus, ModContainer container) {
        ModSounds.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        modBus.addListener(Network::register);
        container.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        LOGGER.info("emotemod: {} sounds, {} emotes bundled", Index.SOUNDS.size(), Index.EMOTES.size());
    }
}
