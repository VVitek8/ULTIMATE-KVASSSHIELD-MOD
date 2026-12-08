package com.example.emotemod;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EmoteMod.MODID);

    public static final DeferredBlock<PianoBlock> PIANO = BLOCKS.register("piano",
            () -> new PianoBlock(BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.WOOD)));
}
