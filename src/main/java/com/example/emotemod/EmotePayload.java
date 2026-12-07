package com.example.emotemod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Сервер -> клиенты: у этой сущности началась эмоция с таким именем файла (без .json). */
public record EmotePayload(int entityId, String name) implements CustomPacketPayload {
    public static final Type<EmotePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EmoteMod.MODID, "emote"));
    public static final StreamCodec<ByteBuf, EmotePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EmotePayload::entityId,
            ByteBufCodecs.STRING_UTF8, EmotePayload::name,
            EmotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
