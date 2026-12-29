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

    /** Boş tetik sesi şimdi çalınabilir mi. */
    public static boolean dryFireDue(long clock, long lastDryFireTick) {
        return lastDryFireTick == Long.MIN_VALUE || clock - lastDryFireTick >= DRY_FIRE_INTERVAL || clock < lastDryFireTick;
    }
}
