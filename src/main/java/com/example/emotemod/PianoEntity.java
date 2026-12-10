package com.example.emotemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Рояль 3x3x2. Падает с вершины мира, на каждом тике ломает все блоки в своём объёме (глубина не ограничена),
 * давит всех живых существ на пути, останавливается на уровне игрока. Бедрок и прочее неломаемое не пробивает.
 */
public class PianoEntity extends Entity {
    private static final double MAX_SPEED = 4.0;   // блоков за тик
    private static final float DAMAGE = 200.0f;

    private double targetY = -1.0E9;

    public PianoEntity(EntityType<? extends PianoEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** Y ног игрока: на этом уровне рояль заканчивает падение. */
    public void setTargetY(double y) {
        this.targetY = y;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) { }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) { }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) { }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public void tick() {
        super.tick();
        double speed = Math.min(MAX_SPEED, 0.4 + tickCount * 0.12);
        double oldY = getY();
        double newY = oldY - speed;
        // сервер двигает и ломает; клиент двигает так же (для плавности), позицию потом выравнивают пакеты
        if (!level().isClientSide && !serverStep(oldY, newY)) return;
        setPos(getX(), newY, getZ());
    }

    /** @return false, если рояль закончил падение и удалён */
    private boolean serverStep(double oldY, double newY) {
        ServerLevel sl = (ServerLevel) level();
        int cx = Mth.floor(getX());
        int cz = Mth.floor(getZ());
        int yHigh = Mth.floor(oldY + 1.99);
        int yLow = Mth.floor(newY);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

        for (int y = yHigh; y >= yLow; y--) {
            if (y < sl.getMinBuildHeight() || y >= sl.getMaxBuildHeight()) continue;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    p.set(cx + dx, y, cz + dz);
                    if (!sl.isLoaded(p)) continue;
                    BlockState st = sl.getBlockState(p);
                    if (st.isAir()) continue;
                    if (st.getDestroySpeed(sl, p) < 0) { // бедрок и т.п.
                        crash(sl);
                        return false;
                    }
                    sl.destroyBlock(p.immutable(), false);
                }
            }
        }

        AABB swept = new AABB(getX() - 1.5, newY, getZ() - 1.5, getX() + 1.5, oldY + 2.0, getZ() + 1.5);
        for (Entity e : sl.getEntities(this, swept, x -> x instanceof LivingEntity && x.isAlive())) {
            e.hurt(ModDamage.source(sl, ModDamage.PIANO), DAMAGE);
        }

        if (newY <= targetY - 1.0) {
            crash(sl);
            return false;
        }
        return true;
    }

    private void crash(ServerLevel sl) {
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 3.0f, 0.5f);
        sl.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.0, getZ(), 3, 1.0, 0.5, 1.0, 0.0);
        discard();
    }
}
