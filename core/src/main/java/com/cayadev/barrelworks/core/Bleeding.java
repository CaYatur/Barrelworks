package com.cayadev.barrelworks.core;

/** Kanama: ağır yara alan, kısa süre can kaybeder. Kanama tek başına öldürmez. */
public final class Bleeding {
    /** Tek atışın zırhtan sonra götürdüğü can bundan çoksa kanatır. */
    public static final double THRESHOLD = 6;
    public static final int TICKS = 200;
    public static final int EVERY = 40;
    public static final float HARM = 1;

    private Bleeding() {
    }

    public static boolean starts(double lost) {
        return lost > THRESHOLD;
    }

    /** Kanamanın bu tickinde can gider mi; süre sondan sayılır. */
    public static boolean due(int ticksLeft) {
        return ticksLeft % EVERY == 0;
    }

    /** Bir seferde giden can: son yarım kalbe dokunmaz. */
    public static float harm(float health) {
        return Math.max(0, Math.min(HARM, health - 1));
    }
}
