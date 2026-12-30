package com.cayadev.barrelworks.net;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.item.AmmoVestItem;
import com.cayadev.barrelworks.item.Gear;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Tuşla yapılan iş. Bütün denetim sunucudadır, paket yalnız tuşun basıldığını söyler. */
public record ActionPayload(int action) implements CustomPacketPayload {
    public static final int RELOAD = 0;
    public static final int ADS_ON = 1;
    public static final int ADS_OFF = 2;
    public static final int FIRE = 3;
    public static final int FIRE_MODE = 4;
    /** Sıradaki mermi çeşidi. */
    public static final int ROUND = 5;
    /** Gece görüş gözlüğünün düğmesi. */
    public static final int GOGGLES = 6;
    /** Havada paraşütü açar. */
    public static final int PARACHUTE = 7;
    /** Giyilen cephane yeleğini açar. */
    public static final int VEST = 8;
    public static final Type<ActionPayload> TYPE = new Type<>(Barrelworks.id("action"));
    public static final StreamCodec<ByteBuf, ActionPayload> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ActionPayload::action, ActionPayload::new);

    @Override
    public Type<ActionPayload> type() {
        return TYPE;
    }

    static void handle(ActionPayload payload, IPayloadContext context) {
        if (Guns.get() != null && context.player() instanceof ServerPlayer player) {
            switch (payload.action()) {
                case RELOAD -> Guns.get().reload(player);
                case ADS_ON -> Guns.get().setAds(player, true);
                case ADS_OFF -> Guns.get().setAds(player, false);
                case FIRE -> Guns.get().shoot(player);
                case FIRE_MODE -> Guns.get().cycleFireMode(player);
                case ROUND -> Guns.get().cycleRound(player);
                case GOGGLES -> Gear.goggles(player);
                case PARACHUTE -> Gear.parachute(player);
                case VEST -> AmmoVestItem.openWorn(player);
                default -> {
                }
            }
        }
    }
}
