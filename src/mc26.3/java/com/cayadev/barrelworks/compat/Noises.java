package com.cayadev.barrelworks.compat;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** Oyunun blok sesleri. */
public final class Noises {
    private Noises() {
    }

    public static SoundEvent woolPlace() {
        return SoundEvents.WOOL_PLACE;
    }

    public static SoundEvent glassHit() {
        return SoundEvents.GLASS_HIT;
    }

    /** Bloğun kırılma sesinin adı; yüzeyin türü bundan anlaşılır. */
    public static String breakName(LevelReader level, BlockState state) {
        return state.getSoundType().getBreakSound().location().getPath();
    }
}
