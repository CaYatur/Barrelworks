package com.cayadev.barrelworks.net;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.gun.Guns;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Eklenti ekranında bir düğmeye basıldı. */
public record RefitPayload(int slotOrdinal, int valueOrdinal) implements CustomPacketPayload {
    public static final Type<RefitPayload> TYPE = new Type<>(Barrelworks.id("gun_refit"));
    public static final StreamCodec<ByteBuf, RefitPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RefitPayload::slotOrdinal,
            ByteBufCodecs.VAR_INT, RefitPayload::valueOrdinal,
            RefitPayload::new
    );

    @Override
    public Type<RefitPayload> type() {
        return TYPE;
    }

    static void handle(RefitPayload payload, IPayloadContext context) {
        if (Guns.get() != null && context.player() instanceof ServerPlayer player) {
            Guns.get().refit(player, payload.slotOrdinal(), payload.valueOrdinal());
        }
    }
}
