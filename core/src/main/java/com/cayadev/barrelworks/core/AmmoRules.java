package com.cayadev.barrelworks.core;

/** Doldurma izni ve boş tetik. */
public final class AmmoRules {
    /** Boş tetik "klik" sesi en fazla bu kadar tickte bir çalar; ses kanalları boğulmaz. */
    public static final int DRY_FIRE_INTERVAL = 10;

    private AmmoRules() {
    }

    /** Silah şu an doldurulabilir mi. Yaratıcı modda mermi aranmaz ve harcanmaz. */
    public static boolean canReload(Gun gun, GunState state, boolean creative, int reserve) {
        return gun != null && state != null && state.room(gun) > 0 && (creative || reserve > 0);
    }

    /** Bir doldurmada yedekten kaç mermi alınır. */
    public static int take(Gun gun, GunState state, boolean creative, int reserve) {
        return creative ? state.room(gun) : Math.min(state.room(gun), Math.max(0, reserve));
    }

    /**
     * Doldurunca hangi çeşit takılır. İstenen çeşit yoksa silahtaki, o da yoksa çantada bulunan ilk çeşit; hiç mermi
     * yoksa null.
     *
     * @param counts çantadaki mermi sayısı, {@link Round} sırasıyla
     */
    public static Round choose(Gun gun, GunState state, boolean creative, int[] counts) {
        if (!gun.ammo().varied()) {
            return creative || counts[Round.BALL.ordinal()] > 0 ? Round.BALL : null;
        }
        if (creative || counts[state.pick().ordinal()] > 0) {
            return state.pick();
        }
        if (counts[state.round().ordinal()] > 0) {
            return state.round();
        }
        for (Round round : Round.values()) {
            if (counts[round.ordinal()] > 0) {
                return round;
            }
        }
        return null;
    }

    /** Çeşit değişecekse silahtaki mermi önce çantaya döner. */
    public static GunState unloaded(GunState state, Round next) {
        return state.round() == next ? state : state.withAmmo(0, false).withRound(next);
    }

    /** Oyuncunun seçebileceği sıradaki çeşit: çantada veya silahta olanlar. Yaratıcı modda hepsi. */
    public static Round next(Gun gun, GunState state, boolean creative, int[] counts) {
        Round[] all = Round.values();
        if (gun.ammo().varied()) {
            for (int i = 1; i < all.length; i++) {
                Round round = all[(state.pick().ordinal() + i) % all.length];
                if (creative || counts[round.ordinal()] > 0 || round == state.round() && state.totalRounds() > 0) {
                    return round;
                }
            }
        }
        return state.pick();
    }

    /** Boş tetik sesi şimdi çalınabilir mi. */
    public static boolean dryFireDue(long clock, long lastDryFireTick) {
        return lastDryFireTick == Long.MIN_VALUE || clock - lastDryFireTick >= DRY_FIRE_INTERVAL || clock < lastDryFireTick;
    }
}
