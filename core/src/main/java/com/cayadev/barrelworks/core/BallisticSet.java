package com.cayadev.barrelworks.core;

/**
 * Modun kendi zırhı, üç seviye. Mermiye karşı elmas ve netheritten iyidir; kılıca karşı birinci seviye demir ile elmas
 * arası, ikinci elmas, üçüncü netherit kadardır. İyi korumanın bedeli yavaşlıktır.
 */
public enum BallisticSet {
    ONE(1, 0.50, 0.00, 1.75F, 33, 3, 7, 6, 3),
    TWO(2, 0.60, 0.03, 2F, 35, 3, 8, 6, 3),
    THREE(3, 0.70, 0.06, 3F, 37, 3, 8, 6, 3);

    /** Parçalar, giyildiği yere göre. */
    public enum Piece {
        HELMET(4, 2), CHESTPLATE(5, 4), LEGGINGS(5, 2), BOOTS(3, 2);

        /** Birinci seviyenin çeliği ve balistik kumaşı; her parça ayrıca bir elmas ister. */
        public final int steel;
        public final int fabric;

        Piece(int steel, int fabric) {
            this.steel = steel;
            this.fabric = fabric;
        }

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private final int level;
    private final double protection;
    private final double slowdown;
    private final float toughness;
    private final int durability;
    private final int[] armor;

    BallisticSet(int level, double protection, double slowdown, float toughness, int durability, int... armor) {
        this.level = level;
        this.protection = protection;
        this.slowdown = slowdown;
        this.toughness = toughness;
        this.durability = durability;
        this.armor = armor;
    }

    public int level() {
        return level;
    }

    /** Parçanın örttüğü bölgede merminin kesilen payı. */
    public double protection() {
        return protection;
    }

    /** Tam setin yavaşlatması. Her parça dörtte birini taşır. */
    public double slowdown() {
        return slowdown;
    }

    /** Oyunun kendi zırh hesabı için parça başına sertlik. */
    public float toughness() {
        return toughness;
    }

    /** Oyunun dayanıklılık çarpanı; elmasta 33, netheritte 37. */
    public int durability() {
        return durability;
    }

    public int armor(Piece piece) {
        return armor[piece.ordinal()];
    }

    public String item(Piece piece) {
        return "ballistic_" + piece.key() + "_" + level;
    }
}
