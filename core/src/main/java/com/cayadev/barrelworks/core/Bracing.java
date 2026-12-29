package com.cayadev.barrelworks.core;

/** Nişan alırken silahı bloğa dayamak: siperin üstü, pencere kenarı, duvarın köşesi. */
public final class Bracing {
    /** Geri tepmenin kalan payı. */
    public static final double RECOIL = 0.60;
    /** Nişandaki sapmanın kalan payı. */
    public static final double SPREAD = 0.50;
    /** Bundan hızlı yürüyen dayanmış sayılmaz, blok/tick. */
    public static final double STILL = 0.06;
    /** Göz hizasının bu kadar altındaki yüzeye dayanılır. Ayakta tam bloğun üstü 0,62 aşağıdadır. */
    public static final double[] BELOW = {0.25, 0.45, 0.66};
    /** Çit gibi ince siperler de tutulsun diye öne üç yerde bakılır. */
    public static final double[] AHEAD = {0.45, 0.70, 0.95};
    public static final double SIDE = 0.55;

    /** Verilen nokta bir bloğun içinde mi. */
    public interface Solid {
        boolean at(double x, double y, double z);
    }

    private Bracing() {
    }

    /**
     * @param x   göz
     * @param yaw bakılan yön, derece
     */
    public static boolean rests(double x, double y, double z, double yaw, Solid solid) {
        double sin = -Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));
        for (double ahead : AHEAD) {
            double ax = x + sin * ahead;
            double az = z + cos * ahead;
            if (solid.at(ax, y, az)) {
                // Önü kapalı: dayanacak yer değil, duvar.
                return false;
            }
            for (double below : BELOW) {
                if (solid.at(ax, y - below, az)) {
                    return true;
                }
            }
        }
        double ax = x + sin * AHEAD[1];
        double az = z + cos * AHEAD[1];
        for (int side = -1; side <= 1; side += 2) {
            if (solid.at(ax - cos * SIDE * side, y, az + sin * SIDE * side)) {
                return true;
            }
        }
        return false;
    }
}
