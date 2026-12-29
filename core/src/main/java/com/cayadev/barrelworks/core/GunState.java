package com.cayadev.barrelworks.core;

import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.Attachment.Underbarrel;

/** Bir silah eşyasının tam durumu: şarjör, namlu içi (+1), ateş modu ve 4 eklenti yuvası. */
public record GunState(
        int loaded,
        boolean chambered,
        FireMode fireMode,
        Optic optic,
        Muzzle muzzle,
        Mag mag,
        Underbarrel underbarrel
) {
    public GunState {
        loaded = Math.max(0, loaded);
        fireMode = fireMode == null ? FireMode.SEMI : fireMode;
        optic = optic == null ? Optic.IRON : optic;
        muzzle = muzzle == null ? Muzzle.NONE : muzzle;
        mag = mag == null ? Mag.STANDARD : mag;
        underbarrel = underbarrel == null ? Underbarrel.NONE : underbarrel;
    }

    public static GunState defaultFor(Gun gun) {
        return new GunState(
                gun.clip(),
                gun.chamberable(),
                gun.defaultFireMode(),
                gun.defaultOptic(),
                Muzzle.NONE,
                Mag.STANDARD,
                Underbarrel.NONE
        );
    }

    /** Eklentiyle birlikte efektif şarjör kapasitesi (namlu içi +1 hariç). */
    public int effectiveClip(Gun gun) {
        if (gun.isLauncher()) {
            return 1;
        }
        if (gun.shellByShell()) {
            return mag == Mag.EXTENDED ? gun.clip() + 2 : gun.clip();
        }
        return Math.max(1, (int) Math.round(gun.clip() * mag.capacityMult()));
    }

    /** Toplam hazır mermi (şarjör + namlu içi). */
    public int totalRounds() {
        return loaded + (chambered ? 1 : 0);
    }

    /** Eklentiyle birlikte doldurma süresi (tick). */
    public int effectiveReloadTicks(Gun gun, boolean tactical) {
        int base = tactical ? gun.tacticalReloadTicks() : gun.emptyReloadTicks();
        return Math.max(10, (int) Math.round(base * mag.reloadTimeMult()));
    }

    /** Pompalı tek fişek ekleme süresi (tick). */
    public int effectiveShellTicks(Gun gun) {
        return Math.max(6, (int) Math.round(gun.shellReloadTicks() * mag.reloadTimeMult()));
    }

    public double effectiveHipSpread(Gun gun) {
        return gun.spread() * underbarrel.hipSpreadMult();
    }

    public double effectiveAdsSpread(Gun gun) {
        return gun.adsSpread() * underbarrel.adsSpreadMult();
    }

    public float effectiveRecoilPitch(Gun gun) {
        return (float) (gun.recoilPitch() * muzzle.verticalRecoilMult() * underbarrel.recoilMult());
    }

    public float effectiveRecoilYaw(Gun gun) {
        return (float) (gun.recoilYaw() * muzzle.horizontalRecoilMult() * underbarrel.recoilMult());
    }

    public float soundRangeFactor() {
        return muzzle.soundRangeMult();
    }

    /** Atışın duyulduğu uzaklık, blok. */
    public double heardFrom() {
        return suppressed() ? 48 : 192;
    }

    public boolean hidesMuzzleFlash() {
        return muzzle.hidesFlash();
    }

    public boolean hasLaser() {
        return underbarrel.laserBeam();
    }

    public boolean suppressed() {
        return muzzle == Muzzle.SUPPRESSOR;
    }

    /** Ateş edildiğinde bir mermi tüketir (namlu içinden veya şarjörden). */
    public GunState consumeRound(Gun gun) {
        if (gun.chamberable()) {
            if (chambered) {
                if (loaded > 0) {
                    // Namlu içi ateşlendi, şarjörden yeni mermi namluya sürüldü.
                    return new GunState(loaded - 1, true, fireMode, optic, muzzle, mag, underbarrel);
                }
                return new GunState(0, false, fireMode, optic, muzzle, mag, underbarrel);
            }
            if (loaded > 0) {
                // Namlusu boş kalmış silah: bir mermi sürülüp atılır, varsa sıradaki namluya girer.
                return loaded == 1 ? withAmmo(0, false) : withAmmo(loaded - 2, true);
            }
            return this;
        }
        return new GunState(Math.max(0, loaded - 1), false, fireMode, optic, muzzle, mag, underbarrel);
    }

    /** Şarjör ve namlu birlikte en çok kaç mermi alır. Namluda mermi varken bir fazlası sığar. */
    public int room(Gun gun) {
        int cap = effectiveClip(gun);
        if (gun.chamberable() && totalRounds() > 0) {
            cap++;
        }
        return Math.max(0, cap - totalRounds());
    }

    /**
     * Şarjöre taken mermi konur. Boş silahta mermilerden biri namluya sürülür; dolu silahta namludaki yerinde kalır.
     * Verilenden bir mermi fazlası veya eksiği hiçbir yolla oluşmaz.
     */
    public GunState reloaded(Gun gun, int taken) {
        int added = Math.clamp(taken, 0, room(gun));
        if (added == 0) {
            return this;
        }
        if (gun.chamberable() && !chambered) {
            return withAmmo(loaded + added - 1, true);
        }
        return withAmmo(loaded + added, chambered);
    }

    /** Pompalıya tek fişek. */
    public GunState addOneShell(Gun gun) {
        int cap = effectiveClip(gun);
        int next = Math.min(cap, loaded + 1);
        return new GunState(next, false, fireMode, optic, muzzle, mag, underbarrel);
    }

    public GunState withAmmo(int nextLoaded, boolean nextChambered) {
        return new GunState(nextLoaded, nextChambered, fireMode, optic, muzzle, mag, underbarrel);
    }

    public GunState withFireMode(FireMode next) {
        return new GunState(loaded, chambered, next, optic, muzzle, mag, underbarrel);
    }

    public GunState withOptic(Optic next) {
        return new GunState(loaded, chambered, fireMode, next, muzzle, mag, underbarrel);
    }

    public GunState withMuzzle(Muzzle next) {
        return new GunState(loaded, chambered, fireMode, optic, next, mag, underbarrel);
    }

    public GunState withMag(Gun gun, Mag next) {
        GunState updated = new GunState(loaded, chambered, fireMode, optic, muzzle, next, underbarrel);
        return updated.withAmmo(Math.min(updated.loaded, updated.effectiveClip(gun)), updated.chambered);
    }

    public GunState withUnderbarrel(Underbarrel next) {
        return new GunState(loaded, chambered, fireMode, optic, muzzle, mag, next);
    }
}
