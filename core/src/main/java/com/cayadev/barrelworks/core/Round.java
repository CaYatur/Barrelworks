package com.cayadev.barrelworks.core;

import java.util.Locale;

/** Mermi çeşidi. Yalnız beş tüfek ve tabanca mermisinin çeşidi vardır; av fişeği, roket ve 40 mm tek türdür, bkz. {@link Ammo#varied()}. */
public enum Round {
    /** Sıradan mermi. */
    BALL("", 1.00, 0, 1.00, 1.0),
    /** Zırh delici: zırhın yüzde 35'ini daha yok sayar, siperden iyi geçer, zırhsıza az vurur. */
    AP("ap", 0.85, 0.35, 1.00, 1.5),
    /** Dağılan uçlu: ete çok vurur, zırhın karşısında zayıftır, siperde çabuk durur. */
    HOLLOW("hollow", 1.25, -1, 1.30, 0.6),
    /** İzli: sıradan mermi gibi vurur, yolu parlar. */
    TRACER("tracer", 1.00, 0, 1.00, 1.0);

    private final String suffix;
    private final double damage;
    private final double penetration;
    private final double armor;
    private final double power;

    Round(String suffix, double damage, double penetration, double armor, double power) {
        this.suffix = suffix;
        this.damage = damage;
        this.penetration = penetration;
        this.armor = armor;
        this.power = power;
    }

    /** Hasar çarpanı. */
    public double damage() {
        return damage;
    }

    /** Bu çeşidin zırhı yok sayma payı. */
    public double penetration(Ammo ammo) {
        return Math.clamp(ammo.penetration() + penetration, 0, 1);
    }

    /** Zırhtan sonra hasarın ne kadarı kalır. */
    public double passes(Ammo ammo, double protection) {
        return BulletArmor.passes(protection * armor, penetration(ammo));
    }

    /** Siper delme gücü. */
    public double power(Ammo ammo) {
        return ammo.power() * power;
    }

    /** Mermi eşyasının kimliği: ammo_556, ammo_556_ap... */
    public String item(Ammo ammo) {
        return suffix.isEmpty() ? ammo.item() : ammo.item() + "_" + suffix;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Round parse(String text) {
        for (Round round : values()) {
            if (round.key().equals(text)) {
                return round;
            }
        }
        return BALL;
    }
}
