package com.example.emotemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Fallable;

/** Рояль. Существует только как падающий блок: при приземлении не ставится, а рассыпается. */
public class PianoBlock extends Block implements Fallable {
    public PianoBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
        if (level instanceof ServerLevel sl) {
            sl.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 2.0f, 0.5f);
            sl.sendParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
    }
}
