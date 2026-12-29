package com.cayadev.barrelworks.core;

/** Nöbetçi taretin sayıları ve dönüşü. */
public final class Turret {
    public static final Gun GUN = Gun.TK4;
    public static final double RANGE = 24;
    public static final int CAPACITY = 240;
    /** Bir taramadaki atış. */
    public static final int BURST = 4;
    /** Taramadaki atışların arası, tick. */
    public static final int GAP = 3;
    /** Taramaların arası, tick. */
    public static final int REST = 14;
    public static final double SPREAD = 1.4;
    /** Bir tick'te döndüğü en çok açı. */
    public static final double TURN = 9;
    /** Hedefe bu kadar dönünce ateş eder. */
    public static final double READY = 4;
    /** Başın döndüğü nokta, blokun tabanından; namlunun ucu, merkezden. */
    public static final double PIVOT = 27 / 40.0;
    public static final double MUZZLE = 28 / 40.0;
    public static final double DOWN = 50;
    public static final double UP = 65;

    private Turret() {
    }

    /** Açıyı hedefe en kısa yoldan, en çok {@code step} kadar çevirir. */
    public static double turn(double from, double to, double step) {
        double left = ((to - from) % 360 + 540) % 360 - 180;
        return from + Math.clamp(left, -step, step);
    }

    public static double off(double from, double to) {
        return Math.abs(((to - from) % 360 + 540) % 360 - 180);
    }
}
