package com.cayadev.barrelworks.itest;

/** İstemci resimleri için açık hava atış alanı: çimen, çit, ağaç, toprak set. */
final class Stage {
    private Stage() {
    }

    static void build(Driver d) throws Exception {
        int y = GunRange.Y;
        // Yeni yüklenen bölgenin ışığı hazır olmadan konan bloklar karanlık kalır.
        d.console("forceload add -32 -48 64 48");
        d.ticks(100);
        String[] steps = {
                "fill -24 %1$d -32 40 %1$d 32 minecraft:grass_block",
                "fill 41 %1$d -32 56 %1$d 32 minecraft:grass_block",
                "fill -10 %1$d -2 42 %1$d 5 minecraft:dirt_path",
                "fill -4 %1$d -2 1 %1$d 5 minecraft:spruce_planks",
                "fill -10 %2$d -9 46 %2$d -9 minecraft:spruce_fence",
                "fill -10 %2$d 11 46 %2$d 11 minecraft:spruce_fence",
                "fill 44 %2$d -8 48 %2$d 10 minecraft:coarse_dirt",
                "fill 45 %3$d -8 48 %3$d 10 minecraft:coarse_dirt",
                "fill 46 %4$d -8 48 %4$d 10 minecraft:coarse_dirt",
                "fill 10 %2$d -6 11 %2$d -5 minecraft:hay_block",
                "fill 10 %3$d -6 10 %3$d -6 minecraft:hay_block",
                "fill 16 %2$d 7 17 %3$d 8 minecraft:oak_log",
                "fill 24 %2$d -6 24 %3$d -3 minecraft:oak_planks",
                "fill 30 %2$d 6 32 %2$d 6 minecraft:mossy_cobblestone",
                "place feature minecraft:fancy_oak 14 %2$d -16",
                "place feature minecraft:oak 26 %2$d -14",
                "place feature minecraft:birch 38 %2$d -18",
                "place feature minecraft:fancy_oak 20 %2$d 18",
                "place feature minecraft:oak 34 %2$d 16",
                "place feature minecraft:birch 8 %2$d 17",
                "place feature minecraft:oak -8 %2$d -15",
                "place feature minecraft:fancy_oak -14 %2$d 16",
                "place feature minecraft:oak -16 %2$d -20",
        };
        for (String step : steps) {
            d.console(String.format(step, y - 1, y, y + 1, y + 2));
        }
    }
}
