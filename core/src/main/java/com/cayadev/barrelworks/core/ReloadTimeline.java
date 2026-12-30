package com.cayadev.barrelworks.core;

/**
 * Doldurmanın anları, toplam sürenin payı olarak. Sesler (sunucu) ve el hareketi (istemci) aynı anları kullanır.
 *
 * @param out     eski şarjörün çıktığı an
 * @param in      yeni şarjörün oturduğu an
 * @param chamber sürgü veya kurma kolunun bırakıldığı an, yoksa 2
 */
public record ReloadTimeline(double out, double in, double chamber) {
    public static final double NONE = 2;

    public static ReloadTimeline of(Gun gun, boolean tactical) {
        return switch (gun) {
            case NT9, BARON -> tactical ? new ReloadTimeline(0.20, 0.66, NONE) : new ReloadTimeline(0.16, 0.54, 0.80);
            case KX338 -> tactical ? new ReloadTimeline(0.24, 0.66, NONE) : new ReloadTimeline(0.20, 0.52, 0.82);
            case LT60 -> new ReloadTimeline(0.30, 0.58, 0.88);
            case RK7 -> new ReloadTimeline(NONE, 0.72, NONE);
            // Namlu kırılır, fişek girer, namlu kapanır.
            // Topta: boş kovanlar dökülür, altı mermi birden girer, top kapanır.
            case RV44 -> new ReloadTimeline(0.26, 0.62, 0.84);
            case BT1, CT2, BL40 -> new ReloadTimeline(0.24, 0.62, 0.84);
            default -> tactical ? new ReloadTimeline(0.24, 0.66, NONE) : new ReloadTimeline(0.18, 0.52, 0.80);
        };
    }

    public boolean chambers() {
        return chamber <= 1;
    }
}
