package com.cayadev.barrelworks.core;

import java.util.Locale;

/** Sekiz mermi türü. Mermi envanterde tek tek durur; silah kendi türünü yakar. */
public enum Ammo {
    NINE_MM("ammo_9mm", 0, 1.25),
    HEAVY("ammo_heavy", 0.10, 1.5),
    NATO_556("ammo_556", 0.10, 2),
    WARSAW_762("ammo_762", 0.20, 2.5),
    SHELL("ammo_shell", 0, 1.1),
    MAGNUM_338("ammo_338", 0.35, 4),
    ROCKET("rk7_rocket", 0, 0),
    /** BL-40'ın el bombası boyundaki mermisi. */
    GRENADE("ammo_40mm", 0, 0);

    private final String item;
    private final double penetration;
    private final double power;

    Ammo(String item, double penetration, double power) {
        this.item = item;
        this.penetration = penetration;
        this.power = power;
    }

    /** Eşyanın kimliği. */
    public String item() {
        return item;
    }

    /** Zırhın korumasının ne kadarını yok sayar, 0..1. */
    public double penetration() {
        return penetration;
    }

    /** Siper delme gücü: kaç blok kalınlığında ağaçta durur, bkz. {@link Cover}. */
    public double power() {
        return power;
    }

    /** Zırh delici, dağılan uçlu ve izli çeşitleri var mı. */
    public boolean varied() {
        return this != SHELL && this != ROCKET && this != GRENADE;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
