package com.cayadev.barrelworks.core;

import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.Attachment.Underbarrel;

/**
 * Bir silah eşyasının tam durumu.
 *
 * @param round  silahtaki merminin çeşidi; bir silahta aynı anda tek çeşit bulunur
 * @param pick   oyuncunun istediği çeşit, sonraki doldurmada takılır
 * @param fired  son onarımdan beri atılan mermi
 * @param charge gece ve termal dürbünün kalan pili, saniye
 */
public record GunState(
        int loaded,
        boolean chambered,
        FireMode fireMode,
        Optic optic,
        Muzzle muzzle,
        Mag mag,
        Underbarrel underbarrel,
        Round round,
        Round pick,
        int fired,
        int charge
) {
    /** Dürbün pilinin bir kızıltaşla dolduğu süre, saniye. */
    public static final int CHARGE = 60;

    public GunState {
        loaded = Math.max(0, loaded);
        fireMode = fireMode == null ? FireMode.SEMI : fireMode;
        optic = optic == null ? Optic.IRON : optic;
        muzzle = muzzle == null ? Muzzle.NONE : muzzle;
        mag = mag == null ? Mag.STANDARD : mag;
        underbarrel = underbarrel == null ? Underbarrel.NONE : underbarrel;
        round = round == null ? Round.BALL : round;
        pick = pick == null ? Round.BALL : pick;
        fired = Math.max(0, fired);
        charge = Math.max(0, charge);
    }

    public static GunState defaultFor(Gun gun) {
        return new GunState(
                gun.clip(),
                gun.chamberable(),
                gun.defaultFireMode(),
                gun.defaultOptic(),
                gun.quiet() ? Muzzle.SUPPRESSOR : Muzzle.NONE,
                Mag.STANDARD,
                Underbarrel.NONE,
                Round.BALL,
                Round.BALL,
                0,
                0
        );
    }

    /** Tezgâhtan çıkan silah boştur. */
    public static GunState emptyFor(Gun gun) {
        return defaultFor(gun).withAmmo(0, false);
    }

    /** Silaha uymayan parçayı düşürür; susturucusu gövdede olan silah her zaman susturuculudur. */
    public GunState fitted(Gun gun) {
        Muzzle right = gun.quiet() ? Muzzle.SUPPRESSOR : gun.supportsMuzzle(muzzle) ? muzzle : Muzzle.NONE;
        return right == muzzle ? this : withMuzzle(right);
    }

    private GunState with(int loaded, boolean chambered, FireMode fireMode, Optic optic, Muzzle muzzle, Mag mag, Underbarrel underbarrel) {
        return new GunState(loaded, chambered, fireMode, optic, muzzle, mag, underbarrel, round, pick, fired, charge);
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

    /** Ömrü bitti: tezgâhta onarılana kadar ateş etmez. */
    public boolean jammed(Gun gun) {
        return fired >= gun.life();
    }

    /** Pili olan gece veya termal dürbün takılı. */
    public boolean seesInDark() {
        return optic.powered() && charge > 0;
    }

    /** Ateş edildiğinde bir mermi tüketir (namlu içinden veya şarjörden). */
    public GunState consumeRound(Gun gun) {
        if (gun.chamberable()) {
            if (chambered) {
                if (loaded > 0) {
                    // Namlu içi ateşlendi, şarjörden yeni mermi namluya sürüldü.
                    return with(loaded - 1, true, fireMode, optic, muzzle, mag, underbarrel);
                }
                return with(0, false, fireMode, optic, muzzle, mag, underbarrel);
            }
            if (loaded > 0) {
                // Namlusu boş kalmış silah: bir mermi sürülüp atılır, varsa sıradaki namluya girer.
                return loaded == 1 ? withAmmo(0, false) : withAmmo(loaded - 2, true);
            }
            return this;
        }
        return with(Math.max(0, loaded - 1), false, fireMode, optic, muzzle, mag, underbarrel);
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
        return with(next, false, fireMode, optic, muzzle, mag, underbarrel);
    }

    public GunState withAmmo(int nextLoaded, boolean nextChambered) {
        return with(nextLoaded, nextChambered, fireMode, optic, muzzle, mag, underbarrel);
    }

    public GunState withFireMode(FireMode next) {
        return with(loaded, chambered, next, optic, muzzle, mag, underbarrel);
    }

    public GunState withOptic(Optic next) {
        return with(loaded, chambered, fireMode, next, muzzle, mag, underbarrel);
    }

    public GunState withMuzzle(Muzzle next) {
        return with(loaded, chambered, fireMode, optic, next, mag, underbarrel);
    }

    public GunState withMag(Gun gun, Mag next) {
        GunState updated = with(loaded, chambered, fireMode, optic, muzzle, next, underbarrel);
        return updated.withAmmo(Math.min(updated.loaded, updated.effectiveClip(gun)), updated.chambered);
    }

    public GunState withUnderbarrel(Underbarrel next) {
        return with(loaded, chambered, fireMode, optic, muzzle, mag, next);
    }

    /** Şarjöre bu çeşit takıldı. */
    public GunState withRound(Round next) {
        return new GunState(loaded, chambered, fireMode, optic, muzzle, mag, underbarrel, next, pick, fired, charge);
    }

    public GunState withPick(Round next) {
        return new GunState(loaded, chambered, fireMode, optic, muzzle, mag, underbarrel, round, next, fired, charge);
    }

    public GunState withFired(int next) {
        return new GunState(loaded, chambered, fireMode, optic, muzzle, mag, underbarrel, round, pick, next, charge);
    }

    public GunState withCharge(int next) {
        return new GunState(loaded, chambered, fireMode, optic, muzzle, mag, underbarrel, round, pick, fired, next);
    }
}
