package com.cayadev.barrelworks.core;

/**
 * Dürbünün hafif sallanması ve nefes tutma. 4 saniye tutulur, sonra dinlenmek gerekir; nefesi biten bir süre daha çok
 * sallanır. Sallanma bakışın kendisini oynatır, mermi ekranda görülen yere gider.
 */
public final class Breath {
    public static final double HOLD = 4;
    /** Boş nefesin yeniden dolma süresi, saniye. */
    public static final double REFILL = 6;
    /** Nefesi bitenin sallanması. */
    public static final double TIRED = 1.7;
    private static final double DEGREES = 0.16;

    private double left = HOLD;
    private boolean spent;
    private boolean holding;
    /** Sallanmanın payı, 0 durgun; ani geçiş olmasın diye yumuşar. */
    private double weight = 1;
    private double phase;

    /** @param want nefes tutma tuşu basılı ve dürbünden bakılıyor */
    public void step(boolean want, boolean braced, double seconds) {
        holding = want && !spent && left > 0;
        if (holding) {
            left = Math.max(0, left - seconds);
            spent = left == 0;
        } else {
            left = Math.min(HOLD, left + seconds * HOLD / REFILL);
            if (left >= HOLD || spent && !want && left > HOLD / 2) {
                spent = false;
            }
        }
        double target = holding ? 0 : (spent ? TIRED : 1) * (braced ? 0.4 : 1);
        weight += (target - weight) * (1 - Math.exp(-seconds * (holding ? 14 : 5)));
        phase += seconds;
    }

    public boolean holding() {
        return holding;
    }

    public boolean spent() {
        return spent;
    }

    /** Kalan nefes, 0..1. */
    public double share() {
        return left / HOLD;
    }

    /** Bakışın yana kayması, derece. */
    public double yaw() {
        return DEGREES * weight * (Math.sin(phase * 0.93) * 0.8 + Math.sin(phase * 2.17 + 1) * 0.2);
    }

    /** Bakışın dikey kayması, derece. */
    public double pitch() {
        return DEGREES * weight * (Math.sin(phase * 1.61 + 0.6) * 0.7 + Math.sin(phase * 0.71) * 0.3);
    }
}
