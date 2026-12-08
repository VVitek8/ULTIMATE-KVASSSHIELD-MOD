package com.example.emotemod;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class Network {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("2");
        r.playToServer(TriggerPayload.TYPE, TriggerPayload.CODEC, ServerHandler::onTrigger);
        r.playToServer(RollDonePayload.TYPE, RollDonePayload.CODEC, ServerHandler::onRollDone);
        r.playToClient(RollPayload.TYPE, RollPayload.CODEC, ClientPayloadHandler::onRoll);
        r.playToClient(EmotePayload.TYPE, EmotePayload.CODEC, ClientPayloadHandler::onEmote);
    }
}
