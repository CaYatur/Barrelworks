package com.cayadev.barrelworks.core;

/** Paraşütün uçuşu, tick başına blok. */
public final class Canopy {
    /** Açılmak için düşüş hızı ve ayağın altındaki en az boşluk. */
    public static final double OPENS = 0.35;
    public static final int ROOM = 4;
    /** Yerçekimiyle birlikte dengede kalınca inişi tick başına 0,25, dalışı 0,55 blok yapan değerler. */
    private static final double FALL = 0.14;
    private static final double DIVE = 0.45;
    private static final double GLIDE = 0.6;

    private Canopy() {
    }

    /** Düşüş hızı yavaşça inişe yaklaşır; eğilince daha çabuk inilir. */
    public static double fall(double vertical, boolean dive) {
        double goal = -(dive ? DIVE : FALL);
        return vertical >= goal ? vertical : vertical + (goal - vertical) * 0.4;
    }

    /** Bakılan yöne süzülme: yatay hızın bir bileşeni. */
    public static double glide(double speed, double look, double forward) {
        double goal = look * GLIDE * Math.clamp(0.35 + forward, 0, 1);
        return speed + (goal - speed) * 0.08;
    }
}
