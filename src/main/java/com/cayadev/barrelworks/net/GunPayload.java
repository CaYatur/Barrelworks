package com.cayadev.barrelworks.net;

import com.cayadev.barrelworks.Barrelworks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Oyuncunun elindeki silahın sunucudaki durumu.
 *
 * @param loaded silahtaki mermi, elde silah yoksa -1
 * @param reload 1 mermisi varken, 0 boşken dolduruyor, doldurmuyorsa -1; ilerlemeyi istemci sayar
 * @param ready  sunucu şu an atış kabul eder; istemci alevi ve sesi yalnız o zaman beklemeden üretir
 */
public record GunPayload(int loaded, int reload, boolean ready) implements CustomPacketPayload {
    public static final GunPayload OFF = new GunPayload(-1, -1, false);
    /** Elde silah yok ama çekilirse ateş eder. */
    public static final GunPayload IDLE = new GunPayload(-1, -1, true);
    public static final Type<GunPayload> TYPE = new Type<>(Barrelworks.id("gun"));
    public static final StreamCodec<FriendlyByteBuf, GunPayload> CODEC = StreamCodec.ofMember((payload, buffer) -> {
        buffer.writeVarInt(payload.loaded + 1);
        buffer.writeVarInt(payload.reload + 1);
        buffer.writeBoolean(payload.ready);
    }, buffer -> new GunPayload(buffer.readVarInt() - 1, buffer.readVarInt() - 1, buffer.readBoolean()));

    @Override
    public Type<GunPayload> type() {
        return TYPE;
    }
}
