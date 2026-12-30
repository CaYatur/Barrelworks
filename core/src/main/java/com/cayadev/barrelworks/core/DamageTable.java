package com.cayadev.barrelworks.core;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;

/**
 * Bir isabetin ne kadar vurduğu. Sunucu hasarı buradan hesaplar, ekran ve eşya açıklaması aynı sayıyı yazar;
 * görünen sayı ile oyundaki hasar ayrılmaz.
 */
public final class DamageTable {
    /** Roket tam merkezde bu kadar can götürür; uzaklaştıkça düzgün azalır ve {@link #ROCKET_REACH} blokta biter. */
    public static final double ROCKET = 30.0;
    public static final double ROCKET_REACH = 6.0;
    /** BL-40'ın bombası: rokete göre daha küçük patlar. */
    public static final double GRENADE = 22.0;
    public static final double GRENADE_REACH = 5.0;
    /** Oyuncunun canı. */
    public static final double FULL_HEALTH = 20.0;

    /** Oyunun kendi setlerinin mermiye karşı koruması; ekrandaki karşılaştırma satırı bunları yazar. */
    public enum Set {
        NONE(0), IRON(0.18), DIAMOND(0.30), NETHERITE(0.36),
        BALLISTIC_1(BallisticSet.ONE.protection()), BALLISTIC_2(BallisticSet.TWO.protection()), BALLISTIC_3(BallisticSet.THREE.protection());

        private final double protection;

        Set(double protection) {
            this.protection = protection;
        }

        public double protection() {
            return protection;
        }
    }

    private DamageTable() {
    }

    /** Tek merminin (pompalıda tek saçmanın) zırhsız hedeften götürdüğü can. */
    public static double bullet(Gun gun, double distance, HitZone zone) {
        return gun.damage(distance) * BallisticsMath.zoneMultiplier(gun, zone) / gun.pellets();
    }

    /** Bir atışın, bütün saçmalar değerse, zırhsız hedeften götürdüğü can. */
    public static double shot(Gun gun, double distance, HitZone zone) {
        return bullet(gun, distance, zone) * gun.pellets();
    }

    /** Canı dolu oyuncuyu deviren atış sayısı. */
    public static int shotsToKill(Gun gun, double distance, HitZone zone, double protection) {
        return shotsToKill(gun, Round.BALL, distance, zone, protection);
    }

    public static int shotsToKill(Gun gun, Round round, double distance, HitZone zone, double protection) {
        double each = shot(gun, distance, zone) * round.damage() * round.passes(gun.ammo(), protection);
        return (int) Math.ceil(FULL_HEALTH / each - 1e-6);
    }

    /** Roketin patladığı yerden uzaklığa göre hasarı. */
    public static double rocket(double distance) {
        return blast(Ammo.ROCKET, distance);
    }

    /** Patlayan merminin tam merkezdeki hasarı. */
    public static double blast(Ammo ammo) {
        return ammo == Ammo.GRENADE ? GRENADE : ROCKET;
    }

    public static double reach(Ammo ammo) {
        return ammo == Ammo.GRENADE ? GRENADE_REACH : ROCKET_REACH;
    }

    public static double blast(Ammo ammo, double distance) {
        double reach = reach(ammo);
        return distance >= reach ? 0 : blast(ammo) * (1 - Math.max(0, distance) / reach);
    }
}
