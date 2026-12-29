package com.cayadev.barrelworks.net;

import com.cayadev.barrelworks.Barrelworks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sunucudan istemciye tek seferlik olaylar: isabet işareti, vurulunca ateşin yönü, başkasının atışı, mermi izi.
 *
 * @param gun yalnız atışta dolu
 */
public record CombatEventPayload(
        int kind,
        int intA,
        int intB,
        int intC,
        double realA,
        double realB,
        double realC,
        double realD,
        double realE,
        double realF,
        String gun
) implements CustomPacketPayload {
    public static final int KIND_HITMARKER = 0;
    public static final int KIND_DAMAGE_DIR = 1;
    public static final int KIND_SHOT_FX = 2;
    public static final int KIND_BULLET_HOLE = 3;
    public static final int KIND_FLASH = 4;

    /** Duvardaki izin boyu. */
    public static final int MARK_LIGHT = 0;
    public static final int MARK_PELLET = 1;
    public static final int MARK_RIFLE = 2;
    public static final int MARK_HEAVY = 3;

    public static final int HIT_BODY = 0;
    public static final int HIT_HEADSHOT = 1;
    public static final int HIT_KILL = 2;

    public static final Type<CombatEventPayload> TYPE = new Type<>(Barrelworks.id("combat_event"));
    public static final StreamCodec<FriendlyByteBuf, CombatEventPayload> CODEC = StreamCodec.ofMember((p, buf) -> {
        buf.writeVarInt(p.kind);
        buf.writeVarInt(p.intA);
        buf.writeVarInt(p.intB);
        buf.writeVarInt(p.intC);
        buf.writeDouble(p.realA);
        buf.writeDouble(p.realB);
        buf.writeDouble(p.realC);
        buf.writeDouble(p.realD);
        buf.writeDouble(p.realE);
        buf.writeDouble(p.realF);
        buf.writeUtf(p.gun, 32);
    }, buf -> new CombatEventPayload(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readUtf(32)
    ));

    public static CombatEventPayload hitmarker(int tier) {
        return new CombatEventPayload(KIND_HITMARKER, tier, 0, 0, 0, 0, 0, 0, 0, 0, "");
    }

    /** @param power 0 ile 1 arası */
    public static CombatEventPayload flash(double power, int ticks) {
        return new CombatEventPayload(KIND_FLASH, ticks, 0, 0, power, 0, 0, 0, 0, 0, "");
    }

    public static CombatEventPayload damageDir(double attackerX, double attackerZ, double amount) {
        return new CombatEventPayload(KIND_DAMAGE_DIR, 0, 0, 0, attackerX, attackerZ, amount, 0, 0, 0, "");
    }

    public static CombatEventPayload shotFx(int shooterId, String gunKey, boolean suppressed, boolean tracer,
                                            double mx, double my, double mz, double ex, double ey, double ez) {
        return new CombatEventPayload(KIND_SHOT_FX, shooterId, suppressed ? 1 : 0, tracer ? 1 : 0,
                mx, my, mz, ex, ey, ez, gunKey);
    }

    /** Merminin katı bloğa çarptığı nokta, yüzey yönü ve blok konumu (istemci mermi izi çıkartması). */
    public static CombatEventPayload bulletHole(double x, double y, double z, int face, int size,
                                                int bx, int by, int bz) {
        return new CombatEventPayload(KIND_BULLET_HOLE, face, size, bx, x, y, z,
                by, bz, 0, "");
    }

    @Override
    public Type<CombatEventPayload> type() {
        return TYPE;
    }
}
