package com.cayadev.barrelworks.core;

import java.util.Locale;

/** Yedi mermi türü. Mermi envanterde tek tek durur; silah kendi türünü yakar. */
public enum Ammo {
    NINE_MM("ammo_9mm", 0),
    HEAVY("ammo_heavy", 0.10),
    NATO_556("ammo_556", 0.10),
    WARSAW_762("ammo_762", 0.20),
    SHELL("ammo_shell", 0),
    MAGNUM_338("ammo_338", 0.35),
    ROCKET("rk7_rocket", 0);

    private final String item;
    private final double penetration;

    Ammo(String item, double penetration) {
        this.item = item;
        this.penetration = penetration;
    }

    /** Eşyanın kimliği. */
    public String item() {
        return item;
    }

    /** Zırhın korumasının ne kadarını yok sayar, 0..1. */
    public double penetration() {
        return penetration;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
