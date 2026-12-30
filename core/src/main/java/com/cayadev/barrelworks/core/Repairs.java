package com.cayadev.barrelworks.core;

/** Tezgâhta çelikle onarım: her çelik, eşyanın sağlamlığının dörtte birini geri getirir. */
public final class Repairs {
    public static final int FULL = 4;

    private Repairs() {
    }

    /** Eşyayı yepyeni yapmanın çeliği. */
    public static int steel(int damage, int max) {
        return damage <= 0 || max <= 0 ? 0 : Math.min(FULL, (int) Math.ceil((double) damage * FULL / max));
    }

    /** Bu kadar çelikten sonra kalan yıpranma. */
    public static int after(int damage, int max, int steel) {
        return steel >= steel(damage, max) ? 0 : Math.max(0, damage - max * steel / FULL);
    }

    /** Onarım setinden sonra kalan yıpranma: tezgâhtan uzakta, eşyanın ömrünün üçte biri geri gelir. */
    public static int kit(int damage, int max) {
        return Math.max(0, damage - (int) Math.ceil(max / 3.0));
    }
}
