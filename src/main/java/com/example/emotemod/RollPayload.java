package com.example.emotemod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Сервер -> игроку: запусти анимацию прокрутки, выпадет исход с таким номером. */
public record RollPayload(int outcome) implements CustomPacketPayload {
    public static final Type<RollPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "roll"));
    public static final StreamCodec<ByteBuf, RollPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, RollPayload::outcome, RollPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
