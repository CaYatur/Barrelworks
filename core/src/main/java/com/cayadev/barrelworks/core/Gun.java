package com.cayadev.barrelworks.core;

import com.cayadev.barrelworks.core.Attachment.Optic;
import java.util.List;
import java.util.Locale;

/**
 * On bir silah, iki toplama silah ve bütün sayıları. Hasar can puanıdır; iki puan bir kalptir.
 *
 * <p>Hasar yakın mesafeye kadar tam işler, sonra uzak mesafeye kadar düzgün azalır ve orada kalır. Pompalıda sayı sekiz
 * saçmanın toplamıdır.
 */
public enum Gun {
    //   sınıf                 mermi             yakın  uzak  blok     şarj ara  dolu boş fişek menzil hız   düşüş sapma nişan saçma kafa  tepme          rpm  namlu
    NT9(WeaponClass.PISTOL, Ammo.NINE_MM, 5.5, 3.8, 12, 35, 15, 5, 26, 34, 0, 64, 140, 4.5, 1.4, 0.32, 1, 2.0, 1.05F, 0.28F, 420, true, List.of(FireMode.SEMI), Optic.IRON),
    BARON(WeaponClass.PISTOL, Ammo.HEAVY, 11, 8, 12, 35, 7, 10, 32, 42, 0, 84, 175, 4.2, 1.8, 0.28, 1, 2.0, 2.85F, 0.65F, 220, true, List.of(FireMode.SEMI), Optic.IRON),
    HM9(WeaponClass.SMG, Ammo.NINE_MM, 5.5, 3.6, 15, 40, 30, 2, 36, 46, 0, 76, 155, 5.0, 2.1, 0.3, 1, 2.0, 0.9F, 0.38F, 750, true, List.of(FireMode.AUTO, FireMode.BURST, FireMode.SEMI), Optic.IRON),
    VX45(WeaponClass.SMG, Ammo.HEAVY, 4.5, 3, 15, 40, 25, 1, 34, 44, 0, 68, 145, 5.5, 2.4, 0.32, 1, 2.0, 0.72F, 0.42F, 1100, true, List.of(FireMode.AUTO, FireMode.BURST), Optic.IRON),
    TK4(WeaponClass.RIFLE, Ammo.NATO_556, 8.5, 6.5, 35, 90, 30, 3, 40, 52, 0, 128, 240, 3.8, 2.2, 0.22, 1, 2.5, 1.18F, 0.36F, 660, true, List.of(FireMode.AUTO, FireMode.SEMI), Optic.IRON),
    KZ47(WeaponClass.RIFLE, Ammo.WARSAW_762, 10.5, 8, 35, 90, 30, 3, 44, 58, 0, 132, 230, 4.0, 2.7, 0.24, 1, 2.5, 1.75F, 0.58F, 560, true, List.of(FireMode.AUTO, FireMode.SEMI), Optic.IRON),
    PG12(WeaponClass.SHOTGUN, Ammo.SHELL, 28, 9.6, 6, 20, 6, 18, 56, 64, 10, 48, 130, 6.5, 5.4, 0.62, 8, 1.5, 3.6F, 0.75F, 75, false, List.of(FireMode.SEMI), Optic.IRON),
    DM14(WeaponClass.DMR, Ammo.WARSAW_762, 13, 11, 50, 120, 14, 7, 44, 56, 0, 168, 290, 3.2, 2.4, 0.14, 1, 2.5, 2.25F, 0.42F, 280, true, List.of(FireMode.SEMI), Optic.SCOPE_2X),
    KX338(WeaponClass.SNIPER, Ammo.MAGNUM_338, 32, 28, 80, 200, 5, 28, 54, 68, 0, 220, 380, 2.4, 3.6, 0.05, 1, 2.5, 4.2F, 0.5F, 46, true, List.of(FireMode.SEMI), Optic.SCOPE_4X),
    LT60(WeaponClass.LMG, Ammo.NATO_556, 7.5, 6, 35, 90, 75, 3, 74, 92, 0, 136, 245, 3.8, 3.1, 0.28, 1, 2.5, 1.32F, 0.56F, 720, false, List.of(FireMode.AUTO), Optic.IRON),
    RK7(WeaponClass.LAUNCHER, Ammo.ROCKET, 30, 30, 0, 1, 1, 40, 64, 64, 0, 140, 44, 4.8, 1.2, 0.45, 1, 1.0, 5.2F, 0.85F, 20, false, List.of(FireMode.SEMI), Optic.IRON),
    // Toplama silahlar: demirden önce, sıradan çalışma masasında yapılır. Zayıf ve yavaştır, eklenti almaz.
    BT1(WeaponClass.PISTOL, Ammo.NINE_MM, 6, 3, 6, 18, 1, 20, 44, 44, 0, 32, 95, 5.0, 2.4, 0.5, 1, 2.0, 3.4F, 0.8F, 60, false, List.of(FireMode.SEMI), Optic.IRON),
    CT2(WeaponClass.SHOTGUN, Ammo.SHELL, 18, 5, 5, 14, 2, 8, 62, 62, 0, 36, 110, 6.5, 6.2, 0.7, 8, 1.5, 4.6F, 1.1F, 150, false, List.of(FireMode.SEMI), Optic.IRON);

    public enum WeaponClass {
        PISTOL, SMG, RIFLE, SHOTGUN, DMR, SNIPER, LMG, LAUNCHER;

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final WeaponClass weaponClass;
    private final Ammo ammo;
    private final double near;
    private final double far;
    private final int nearBlocks;
    private final int farBlocks;
    private final int clip;
    private final int interval;
    private final int tacticalReload;
    private final int emptyReload;
    private final int shellReload;
    private final int range;
    private final double muzzleVelocity;
    private final double gravityDrop;
    private final double spread;
    private final double adsSpreadFactor;
    private final int pellets;
    private final double headshotMultiplier;
    private final float recoilPitch;
    private final float recoilYaw;
    private final int rpm;
    private final boolean chamberable;
    private final List<FireMode> fireModes;
    private final Optic defaultOptic;

    Gun(WeaponClass weaponClass, Ammo ammo, double near, double far, int nearBlocks, int farBlocks,
        int clip, int interval, int tacticalReload, int emptyReload, int shellReload, int range,
        double muzzleVelocity, double gravityDrop, double spread, double adsSpreadFactor, int pellets,
        double headshotMultiplier, float recoilPitch, float recoilYaw, int rpm,
        boolean chamberable, List<FireMode> fireModes, Optic defaultOptic) {
        this.weaponClass = weaponClass;
        this.ammo = ammo;
        this.near = near;
        this.far = far;
        this.nearBlocks = nearBlocks;
        this.farBlocks = farBlocks;
        this.clip = clip;
        this.interval = interval;
        this.tacticalReload = tacticalReload;
        this.emptyReload = emptyReload;
        this.shellReload = shellReload;
        this.range = range;
        this.muzzleVelocity = muzzleVelocity;
        this.gravityDrop = gravityDrop;
        this.spread = spread;
        this.adsSpreadFactor = adsSpreadFactor;
        this.pellets = pellets;
        this.headshotMultiplier = headshotMultiplier;
        this.recoilPitch = recoilPitch;
        this.recoilYaw = recoilYaw;
        this.rpm = rpm;
        this.chamberable = chamberable;
        this.fireModes = fireModes;
        this.defaultOptic = defaultOptic;
    }

    /** Zırhsız gövdeye tek atışın hasarı; pompalıda bütün saçmaların toplamı. */
    public double damage(double distance) {
        double at = Math.clamp((distance - nearBlocks) / Math.max(1, farBlocks - nearBlocks), 0, 1);
        return near + (far - near) * at;
    }

    /** Hasarın tam işlediği en uzak blok. */
    public int nearBlocks() {
        return nearBlocks;
    }

    /** Hasarın en aza indiği blok. */
    public int farBlocks() {
        return farBlocks;
    }

    public WeaponClass weaponClass() {
        return weaponClass;
    }

    public Ammo ammo() {
        return ammo;
    }

    public int clip() {
        return clip;
    }

    /** İki atış arası, tam tick. */
    public int interval() {
        return interval;
    }

    /** Dakikadaki atış sayısı (RPM). */
    public int rpm() {
        return rpm;
    }

    /** İki atış arası, küsuratıyla. VX-45'in 1100 atışı tam tick'e sığmaz. */
    public double ticksPerShot() {
        return Math.max(1.0, 1200.0 / Math.max(1, rpm));
    }

    /** Seri atıştaki mermi sayısı: VX-45 2, ötekiler 3. */
    public int burstSize() {
        return this == VX45 ? 2 : 3;
    }

    /** Bir seriden sonraki seriye kadar geçen süre. */
    public double burstTicks(double rate) {
        return rate * burstSize() + 2.5;
    }

    /** Nişana geçiş süresi, tick. Sunucu kalça ile nişan sapması arasını bununla yürütür. */
    public double adsTicks() {
        return switch (weaponClass) {
            case PISTOL -> 3.5;
            case SMG -> 4.0;
            case RIFLE, SHOTGUN -> 5.0;
            case DMR -> 6.0;
            case SNIPER -> 7.0;
            case LMG, LAUNCHER -> 8.0;
        };
    }

    /** Silahı ele alma süresi, tick. */
    public double drawTicks() {
        return switch (weaponClass) {
            case PISTOL -> 6;
            case SMG -> 8;
            case RIFLE, SHOTGUN, DMR -> 10;
            case SNIPER -> 12;
            case LMG, LAUNCHER -> 14;
        };
    }

    public int tacticalReloadTicks() {
        return tacticalReload;
    }

    public int emptyReloadTicks() {
        return emptyReload;
    }

    public int shellReloadTicks() {
        return shellReload;
    }

    public int range() {
        return range;
    }

    public double muzzleVelocity() {
        return muzzleVelocity;
    }

    public double gravityDrop() {
        return gravityDrop;
    }

    /** Nişan almadan atışın sapması, derece. */
    public double spread() {
        return spread;
    }

    /** Nişan alırken (ADS) sapma, derece. */
    public double adsSpread() {
        return spread * adsSpreadFactor;
    }

    public int pellets() {
        return pellets;
    }

    public double headshotMultiplier() {
        return headshotMultiplier;
    }

    public float recoilPitch() {
        return recoilPitch;
    }

    public float recoilYaw() {
        return recoilYaw;
    }

    public boolean chamberable() {
        return chamberable;
    }

    public boolean shellByShell() {
        return this == PG12;
    }

    public boolean isBoltAction() {
        return this == KX338;
    }

    public boolean isPumpAction() {
        return this == PG12;
    }

    public boolean isLauncher() {
        return this == RK7;
    }

    /** Çalışma masasında yapılan ilkel silah. */
    /** Tutukluk yapana kadar atış: yüz şarjör. TK-4 için 3.000. */
    public int life() {
        return clip() * 100;
    }

    public boolean makeshift() {
        return this == BT1 || this == CT2;
    }

    /** Namlu, şarjör ve öteki yuvalarına eklenti takılır mı. */
    public boolean takesParts() {
        return !isLauncher() && !makeshift();
    }

    /** Namlusu ortadan kırılarak dolan silah. */
    public boolean breakAction() {
        return makeshift();
    }

    public boolean supportsSuppressor() {
        return takesParts() && this != PG12 && this != LT60;
    }

    public boolean supportsUnderbarrel() {
        return weaponClass != WeaponClass.PISTOL && takesParts();
    }

    public boolean supportsOptic(Optic optic) {
        if (!takesParts()) {
            return optic == Optic.IRON;
        }
        if (weaponClass == WeaponClass.PISTOL) {
            return optic == Optic.IRON || optic == Optic.RED_DOT;
        }
        if (weaponClass == WeaponClass.SHOTGUN || weaponClass == WeaponClass.SMG) {
            return optic == Optic.IRON || optic == Optic.RED_DOT || optic == Optic.HOLO || optic == Optic.SCOPE_2X;
        }
        return true;
    }

    public List<FireMode> fireModes() {
        return fireModes;
    }

    public FireMode defaultFireMode() {
        return fireModes.get(0);
    }

    public Optic defaultOptic() {
        return defaultOptic;
    }

    public boolean sidearm() {
        return weaponClass == WeaponClass.PISTOL;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Gun parse(String text) {
        for (Gun gun : values()) {
            if (gun.key().equals(text)) {
                return gun;
            }
        }
        return null;
    }
}
