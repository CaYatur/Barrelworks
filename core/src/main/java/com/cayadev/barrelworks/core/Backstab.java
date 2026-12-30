package com.cayadev.barrelworks.core;

/** Bıçağın arkadan vuruşu. */
public final class Backstab {
    /** Arkadan vurulunca eklenen can. */
    public static final float BONUS = 6;

    private Backstab() {
    }

    /**
     * Saldıran, bakılan yönün arkasındaki 120 derecelik dilimde mi.
     *
     * @param yaw vurulanın baktığı yön, oyunun açısıyla (0 güney)
     * @param dx  vurulandan saldırana doğru
     */
    public static boolean behind(double yaw, double dx, double dz) {
        double length = Math.hypot(dx, dz);
        if (length < 1e-6) {
            return false;
        }
        double turn = Math.toRadians(yaw);
        return (-Math.sin(turn) * dx + Math.cos(turn) * dz) / length < -0.5;
    }
}
