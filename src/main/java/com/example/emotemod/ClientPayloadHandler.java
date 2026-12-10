package com.example.emotemod;

import com.example.emotemod.client.EmoteLibrary;
import com.example.emotemod.client.RollOverlay;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {
    public static void onEmote(EmotePayload payload, IPayloadContext ctx) {
        EmoteLibrary.play(payload.entityId(), payload.name());
    }

    public static void onRoll(RollPayload payload, IPayloadContext ctx) {
        RollOverlay.start(Outcome.byIndex(payload.outcome()), payload.weights());
    }
}
