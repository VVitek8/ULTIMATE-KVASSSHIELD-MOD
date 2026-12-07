package com.example.emotemod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Клиент -> сервер: игрок нажал кнопку. */
public record TriggerPayload() implements CustomPacketPayload {
    public static final Type<TriggerPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "trigger"));
    public static final StreamCodec<ByteBuf, TriggerPayload> CODEC = StreamCodec.unit(new TriggerPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
