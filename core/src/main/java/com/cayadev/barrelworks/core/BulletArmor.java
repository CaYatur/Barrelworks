package com.cayadev.barrelworks.core;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;

/**
 * Zırhın mermiyi durdurması. Oyunun kendi zırh hesabı mermiye uygulanmaz, yerine bu işler: her parça yalnız örttüğü
 * bölgeyi korur. Miğfer kafayı, göğüslük gövdeyi, pantolon ile botun ortalaması kol ve bacağı.
 *
 * <p>Sıradan setlerde koruma: demir %18, elmas %30, netherit %36. Mermi zırhı kılıç gibi yıpratmaz, bkz. {@link #WEAR_EVERY}.
 */
public final class BulletArmor {
    /** Bütün büyülerle birlikte en yüksek koruma. */
    public static final double CAP = 0.80;
    /** Büyüsüz bir parçanın en yüksek koruması; başka modların çok güçlü zırhı da bunu geçemez. */
    public static final double PIECE_CAP = 0.48;
    public static final double PROTECTION_LEVEL = 0.02;
    public static final double PROJECTILE_LEVEL = 0.03;
    /** Bir parça mermiden en çok bu kadar tickte bir yıpranır, arada kaç mermi yerse yesin. */
    public static final int WEAR_EVERY = 200;
    /** Bir yıpranmanın parçanın toplam sağlamlığına oranı. */
    public static final double WEAR_SHARE = 0.01;

    /** Yuvalar ve demir parçanın zırh puanı. */
    public enum Slot {
        HELMET(2), CHEST(6), LEGS(5), BOOTS(2), ANIMAL(5);

        private final double iron;

        Slot(double iron) {
            this.iron = iron;
        }
    }

    private BulletArmor() {
    }

    /** Parçanın büyüsüz koruması, oyunun zırh ve sertlik puanından. */
    public static double piece(Slot slot, double armor, double toughness) {
        if (armor <= 0) {
            return 0;
        }
        return Math.min(PIECE_CAP, 0.18 * Math.min(1, armor / slot.iron) + 0.06 * Math.max(0, toughness));
    }

    /** Koruma ve Mermi Koruması büyüsünün o parçaya eklediği pay. */
    public static double enchanted(double piece, int protection, int projectile) {
        return piece + PROTECTION_LEVEL * Math.max(0, protection) + PROJECTILE_LEVEL * Math.max(0, projectile);
    }

    /** Parçaların korumasından isabet bölgesinin koruması. */
    public static double zone(HitZone zone, double helmet, double chest, double legs, double boots) {
        return Math.clamp(switch (zone) {
            case HEAD -> helmet;
            case BODY -> chest;
            case LIMB -> (legs + boots) / 2;
        }, 0, CAP);
    }

    /** Korumadan sonra merminin hasarının ne kadarı kalır. Delici mermi korumanın bir kısmını yok sayar. */
    public static double passes(double protection, double penetration) {
        return 1 - Math.clamp(protection, 0, CAP) * (1 - Math.clamp(penetration, 0, 1));
    }

    /** Bir yıpranmada düşen sağlamlık. */
    public static int wear(int maxDamage) {
        return Math.max(1, (int) Math.ceil(maxDamage * WEAR_SHARE));
    }

    /** Parça şimdi yıpranır mı. */
    public static boolean wearDue(long now, long last) {
        return last == Long.MIN_VALUE || now - last >= WEAR_EVERY || now < last;
    }
}
