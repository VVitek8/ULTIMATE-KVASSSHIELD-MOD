package com.example.emotemod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Клиент -> сервер: анимация закончилась, применяй исход. */
public record RollDonePayload() implements CustomPacketPayload {
    public static final Type<RollDonePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "roll_done"));
    public static final StreamCodec<ByteBuf, RollDonePayload> CODEC = StreamCodec.unit(new RollDonePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
