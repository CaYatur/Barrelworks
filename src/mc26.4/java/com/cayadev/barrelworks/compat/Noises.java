package com.cayadev.barrelworks.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** Oyunun blok sesleri. */
public final class Noises {
    private Noises() {
    }

    public static SoundEvent woolPlace() {
        return SoundEvents.WOOL.placeSound().orElseThrow().value();
    }

    public static SoundEvent glassHit() {
        return SoundEvents.GLASS.hitSound().orElseThrow().value();
    }

    /** Bloğun kırılma sesinin adı; yüzeyin türü bundan anlaşılır. */
    public static String breakName(LevelReader level, BlockState state) {
        return level == null ? "" : state.getSounds(level, BlockPos.ZERO, null).breakSound().map(sound -> sound.value().location().getPath()).orElse("");
    }
}
