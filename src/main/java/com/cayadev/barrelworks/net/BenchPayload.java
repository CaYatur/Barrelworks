package com.cayadev.barrelworks.net;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.bench.Workbench;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Tezgâh ekranında bir düğmeye basıldı: üret ya da tezgâhı yükselt. */
public record BenchPayload(BlockPos pos, String recipe, int times) implements CustomPacketPayload {
    /** Tarif yerine yükseltme. */
    public static final String UPGRADE = "+";
    public static final Type<BenchPayload> TYPE = new Type<>(Barrelworks.id("bench"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BenchPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BenchPayload::pos,
            ByteBufCodecs.stringUtf8(64), BenchPayload::recipe,
            ByteBufCodecs.VAR_INT, BenchPayload::times,
            BenchPayload::new);

    @Override
    public Type<BenchPayload> type() {
        return TYPE;
    }

    static void handle(BenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            if (payload.recipe().equals(UPGRADE)) {
                Workbench.upgrade(player, payload.pos());
            } else {
                Workbench.craft(player, payload.pos(), payload.recipe(), payload.times());
            }
        }
    }
}
