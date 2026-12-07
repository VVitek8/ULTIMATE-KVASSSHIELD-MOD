package com.example.emotemod;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class Network {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToServer(TriggerPayload.TYPE, TriggerPayload.CODEC, ServerHandler::onTrigger);
        r.playToClient(EmotePayload.TYPE, EmotePayload.CODEC, ClientPayloadHandler::onEmote);
    }
}
