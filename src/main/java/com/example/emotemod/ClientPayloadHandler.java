package com.example.emotemod;

import com.example.emotemod.client.EmoteLibrary;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {
    public static void onEmote(EmotePayload payload, IPayloadContext ctx) {
        EmoteLibrary.play(payload.entityId(), payload.name());
    }
}
