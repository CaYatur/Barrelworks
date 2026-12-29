package com.cayadev.barrelworks.core;

/**
 * Siper: mermi ince ve yumuşak bloktan zayıflayarak geçer, sert blokta durur. Direnç bir tam blok kalınlık içindir; kapı
 * veya kapak gibi ince parça, kalınlığı kadar yavaşlatır.
 */
public enum Cover {
    /** Yaprak, çalı, demir parmaklık. */
    LEAVES(0.35),
    /** Yün, halı, yatak, saman. */
    CLOTH(0.50),
    /** Baltayla kesilen her şey: kalas, kütük, kapı, sandık. */
    WOOD(1.00),
    /** Taş, toprak, metal ve ötekiler. */
    HARD(Double.POSITIVE_INFINITY);

    private final double perBlock;

    Cover(double perBlock) {
        this.perBlock = perBlock;
    }

    /** Merminin bu kalınlıkta harcadığı güç. */
    public double cost(double thickness) {
        return this == HARD ? Double.POSITIVE_INFINITY : perBlock * Math.max(0, thickness);
    }

    /** Harcanan güçten sonra hasarın ne kadarı kalır, 1..0. Sıfırda mermi blokta durur. */
    public static double left(double power, double spent) {
        return power <= 0 || spent >= power ? 0 : 1 - spent / power;
    }

    /** Tam blok kalınlığında tek duvarın arkasına hasarın ne kadarı geçer. */
    public double behind(Ammo ammo) {
        return left(ammo.power(), cost(1));
    }
}
