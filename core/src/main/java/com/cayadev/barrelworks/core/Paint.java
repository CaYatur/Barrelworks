package com.cayadev.barrelworks.core;

import java.util.Locale;

/** Silahın boyası. Yalnız görünüşü değiştirir, hiçbir sayıya dokunmaz. */
public enum Paint {
    /** Boyasız; kutusu boya sökücüdür. */
    NONE("", ""),
    DESERT("minecraft:yellow_dye", "minecraft:brown_dye"),
    FOREST("minecraft:green_dye", "minecraft:brown_dye"),
    SNOW("minecraft:white_dye", "minecraft:light_gray_dye"),
    CITY("minecraft:gray_dye", "minecraft:light_blue_dye"),
    EMBER("minecraft:red_dye", "minecraft:black_dye"),
    GOLD("minecraft:gold_ingot", "minecraft:orange_dye");

    private final String dye;
    private final String second;

    Paint(String dye, String second) {
        this.dye = dye;
        this.second = second;
    }

    public String dye() {
        return dye;
    }

    public String second() {
        return second;
    }

    /** Boya kutusunun eşya kimliği. */
    public String can() {
        return this == NONE ? "paint_remover" : "paint_" + key();
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Paint parse(String text) {
        for (Paint paint : values()) {
            if (paint.key().equals(text)) {
                return paint;
            }
        }
        return NONE;
    }
}
