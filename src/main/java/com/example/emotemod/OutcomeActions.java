package com.example.emotemod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

/** Что реально происходит, когда анимация закончилась (выполняется на сервере). */
public class OutcomeActions {
    /** С какой высоты над игроком падает рояль. */
    private static final int PIANO_HEIGHT = 48;

    public static void apply(ServerPlayer player, Outcome outcome) {
        if (!player.isAlive()) return;
        switch (outcome) {
            case NOTHING -> { }
            case SOUND -> playSound(player);
            case EMOTE -> playEmote(player);
            case DEATH -> die(player);
            case JABA -> jaba(player);
            case PIANO -> piano(player);
        }
    }

    private static void playSound(ServerPlayer player) {
        if (Index.SOUNDS.isEmpty()) return;
        String name = Index.SOUNDS.get(player.getRandom().nextInt(Index.SOUNDS.size()));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.BY_NAME.get(name).get(), SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private static void playEmote(ServerPlayer player) {
        if (Index.EMOTES.isEmpty()) return;
        String name = Index.EMOTES.get(player.getRandom().nextInt(Index.EMOTES.size()));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new EmotePayload(player.getId(), name));
    }

    /** Вещи очищаются ДО смерти, поэтому keepInventory их не спасает. */
    private static void die(ServerPlayer player) {
        player.getInventory().clearContent(); // основной инвентарь + броня + вторая рука
        // свой тип урона "jackpot" (сообщение смерти из lang), обходит креатив/броню/эффекты через теги
        player.hurt(ModDamage.source(player.level(), ModDamage.JACKPOT), Float.MAX_VALUE);
        if (player.isAlive()) player.kill();
    }

    private static void jaba(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(ModEffects.JABA_SIMULATOR,
                CommonConfig.JABA_SECONDS.get() * 20, 0, false, true, true));
    }

    private static void piano(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos feet = player.blockPosition();
        int x = feet.getX(), z = feet.getZ();
        int startY = feet.getY() + 2;               // сразу над головой
        int topY = level.getMaxBuildHeight() - 1;
        if (startY > topY - 3) { noPiano(player); return; }

        BlockPos.MutableBlockPos cur = new BlockPos.MutableBlockPos();

        // Рояль 3x3: над игроком по всей высоте в этих 9 колоннах не должно быть бедрока (и прочего неломаемого)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = startY; y <= topY; y++) {
                    cur.set(x + dx, y, z + dz);
                    if (!level.isLoaded(cur)) continue;
                    BlockState st = level.getBlockState(cur);
                    if (st.is(Blocks.BEDROCK) || st.getDestroySpeed(level, cur) < 0) {
                        noPiano(player);
                        return;
                    }
                }
            }
        }

        // Рояль появляется на вершине мира над игроком и падает, ломая всё на пути
        PianoEntity piano = new PianoEntity(ModEntities.PIANO.get(), level);
        piano.setPos(x + 0.5, topY - 1, z + 0.5);
        piano.setYRot(player.getRandom().nextInt(4) * 90.0f);
        piano.setTargetY(player.getY());
        level.addFreshEntity(piano);
    }

    private static void noPiano(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("сегодня без рояля"));
    }
}
