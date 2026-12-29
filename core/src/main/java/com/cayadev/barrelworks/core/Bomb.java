package com.cayadev.barrelworks.core;

import java.util.Locale;

/** Elle atılan dört bomba ve sayıları. */
public enum Bomb {
    /** Parça tesirli: iki buçuk saniyede patlar. */
    FRAG("frag_grenade", 50),
    FLASH("flashbang", 32),
    SMOKE("smoke_grenade", 42),
    /** Değdiği yerde kırılır. */
    MOLOTOV("molotov", 100);

    /** Parça bombası tam yanındakinden bu kadar can götürür, {@link #FRAG_REACH} blokta biter. */
    public static final double FRAG_DAMAGE = 26;
    public static final double FRAG_REACH = 8;
    public static final double FLASH_REACH = 18;
    /** Tam bakan oyuncunun ekranı en çok bu kadar beyaz kalır, tick. */
    public static final int FLASH_TICKS = 95;
    /** Canavarlar bu uzaklığa kadar sersemler. */
    public static final double FLASH_MOBS = 12;
    public static final int FLASH_MOB_TICKS = 80;
    public static final double SMOKE_RADIUS = 8;
    public static final int SMOKE_TICKS = 360;
    public static final double FIRE_RADIUS = 3.2;
    public static final int FIRE_TICKS = 160;
    /** Alevin içindekinden her yarım saniyede giden can. */
    public static final double FIRE_DAMAGE = 2;
    /** Bir bombadan sonra yenisi atılana kadar, tick. */
    public static final int WAIT = 20;

    private final String item;
    private final int fuse;

    Bomb(String item, int fuse) {
        this.item = item;
        this.fuse = fuse;
    }

    public String item() {
        return item;
    }

    public int fuse() {
        return fuse;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Zırhsız ve açıktaki hedefin kaybettiği can. Yakında yavaş, uzakta hızlı azalır. */
    public static double frag(double distance) {
        double share = Math.clamp(distance / FRAG_REACH, 0, 1);
        return FRAG_DAMAGE * (1 - share * share);
    }

    /**
     * Sersemletmenin gücü, 0 yok, 1 tam.
     *
     * @param look bakışın bombaya dönüklüğü: 1 tam bakıyor, -1 sırtı dönük
     */
    public static double flash(double distance, double look, boolean covered) {
        if (covered || distance >= FLASH_REACH) {
            return 0;
        }
        double turn = look >= 0.55 ? 1 : look >= 0 ? 0.35 + look / 0.55 * 0.65 : 0.15 * (1 + look * 0.5);
        return Math.clamp((1 - distance / FLASH_REACH * 0.7) * turn, 0, 1);
    }
}
