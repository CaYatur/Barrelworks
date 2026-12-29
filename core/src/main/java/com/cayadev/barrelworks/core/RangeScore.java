package com.cayadev.barrelworks.core;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Atış poligonunun süresi, puanları ve sıralaması. */
public final class RangeScore {
    /** Sağ tıktan ilk hedefe kadar, tick. */
    public static final int COUNTDOWN = 60;
    public static final int LENGTH = 60 * 20;
    /** Aynı anda ayakta duran hedef. */
    public static final int TARGETS = 3;
    /** Vurulmayan hedef bu kadar durup başka yerde çıkar. */
    public static final int STAY = 120;
    public static final int KEPT = 5;
    public static final double NEAREST = 8;
    public static final double FARTHEST = 30;

    /** Panodaki bir satır. */
    public record Entry(String name, int points) {
    }

    private RangeScore() {
    }

    /** Uzaktaki hedef daha çok kazandırır: on bloktan sonra her iki blok için bir puan. */
    public static int points(HitZone zone, double distance) {
        int base = switch (zone) {
            case HEAD -> 25;
            case BODY -> 10;
            case LIMB -> 5;
        };
        return base + (int) Math.max(0, (distance - 10) / 2);
    }

    /** Her oyuncunun yalnız en iyi sonucu kalır, en çok beş kişi. Eşitlikte önce yapan üsttedir. */
    public static List<Entry> add(List<Entry> board, String name, int points) {
        List<Entry> next = new ArrayList<>(board);
        for (Entry old : board) {
            if (old.name().equals(name)) {
                if (old.points() >= points) {
                    return board;
                }
                next.remove(old);
            }
        }
        if (points > 0) {
            next.add(new Entry(name, points));
        }
        next.sort(Comparator.comparingInt(Entry::points).reversed());
        return List.copyOf(next.subList(0, Math.min(KEPT, next.size())));
    }
}
