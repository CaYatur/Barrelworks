package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Yere konan patlayıcıların sayıları. İkisi de blok kırmaz; sunucu ayarından açılabilir. */
public final class Explosives {
    public static final double MINE = 20;
    public static final double MINE_REACH = 4;
    public static final double CHARGE = 28;
    public static final double CHARGE_REACH = 6;

    private Explosives() {
    }

    private static double fall(double full, double reach, double distance) {
        return distance >= reach ? 0 : full * (1 - distance / reach);
    }

    public static void mine(ServerLevel level, Vec3 at, ServerPlayer owner) {
        Blast.at(level, at, null, owner, Guns.LANDMINE, distance -> fall(MINE, MINE_REACH, distance), MINE_REACH, 2.2F, BarrelworksConfig.EXPLOSIVES_BREAK_BLOCKS.get());
    }

    public static void charge(ServerLevel level, Vec3 at, ServerPlayer owner) {
        Blast.at(level, at, null, owner, Guns.CHARGE, distance -> fall(CHARGE, CHARGE_REACH, distance), CHARGE_REACH, 3.6F, BarrelworksConfig.EXPLOSIVES_BREAK_BLOCKS.get());
    }
}
