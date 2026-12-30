package com.cayadev.barrelworks.core;

/**
 * Atış saatinin ölçüsü, tick. Sunucu takılınca geçen gerçek zamanı da sayar ki bekleyen mermiler yutulmasın. Takılmadan
 * sonra sunucunun arka arkaya yetiştirdiği tick'ler aynı zamanı ikinci kez saymaz; saysaydı silahlar bir süre iki kat hızlı atardı.
 */
public final class TickClock {
    private static final double MOST = 40;
    private double now;
    /** Takılırken önceden sayılan süre. */
    private double ahead;

    public double now() {
        return now;
    }

    /** @param elapsed bir önceki tick'ten beri geçen gerçek süre, tick */
    public void tick(double elapsed) {
        double step = Math.clamp(elapsed, 0, MOST);
        if (step < 1) {
            double back = Math.min(ahead, 1 - step);
            ahead -= back;
            step = 1 - back;
        } else {
            ahead = Math.min(MOST, ahead + step - 1);
        }
        now += step;
    }
}
