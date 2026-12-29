package com.cayadev.barrelworks.compat;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Blokların sesi: 26.3'te sabit bir nesne, sonrasında veri paketi kaydı. */
public final class Props {
    private Props() {
    }

    public static Properties metal(Properties properties) {
        return properties.sound(SoundType.METAL);
    }

    public static Properties wood(Properties properties) {
        return properties.sound(SoundType.WOOD);
    }

    public static Properties sand(Properties properties) {
        return properties.sound(SoundType.SAND);
    }

    public static Properties wire(Properties properties) {
        return properties.sound(SoundType.CHAIN);
    }
}
