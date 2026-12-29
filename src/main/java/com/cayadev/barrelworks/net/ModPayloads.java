package com.cayadev.barrelworks.net;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModPayloads {
    private ModPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(GunPayload.TYPE, GunPayload.CODEC);
        registrar.playToClient(CombatEventPayload.TYPE, CombatEventPayload.CODEC);
        registrar.playToClient(SmokePayload.TYPE, SmokePayload.CODEC);
        registrar.playToServer(ActionPayload.TYPE, ActionPayload.CODEC, ActionPayload::handle);
        registrar.playToServer(RefitPayload.TYPE, RefitPayload.CODEC, RefitPayload::handle);
        registrar.playToServer(BenchPayload.TYPE, BenchPayload.CODEC, BenchPayload::handle);
    }
}
