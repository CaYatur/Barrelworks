package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cayadev.barrelworks.core.BallisticSet.Piece;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BallisticSetTest {
    private static int[] body(Gun gun) {
        int[] out = new int[3];
        for (BallisticSet set : BallisticSet.values()) {
            out[set.ordinal()] = DamageTable.shotsToKill(gun, 2, HitZone.BODY, set.protection());
        }
        return out;
    }

    /** Plandaki "Zırhlıya karşı gövdeden kaç mermi" tablosu. */
    @Test
    void setlereKarsiOldurmeSayisi() {
        Map<Gun, int[]> plan = new EnumMap<>(Gun.class);
        plan.put(Gun.NT9, new int[] {8, 10, 13});
        plan.put(Gun.HM9, new int[] {8, 10, 13});
        plan.put(Gun.VX45, new int[] {9, 10, 13});
        plan.put(Gun.BARON, new int[] {4, 4, 5});
        plan.put(Gun.TK4, new int[] {5, 6, 7});
        plan.put(Gun.KZ47, new int[] {4, 4, 5});
        plan.put(Gun.LT60, new int[] {5, 6, 8});
        plan.put(Gun.DM14, new int[] {3, 3, 4});
        plan.put(Gun.KX338, new int[] {1, 2, 2});
        plan.put(Gun.PG12, new int[] {2, 2, 3});
        plan.forEach((gun, expected) -> assertArrayEquals(expected, body(gun), gun.name()));
    }

    /** Plandaki "TK-4 karşısında set ve büyü" tablosu: büyüsüz, Koruma IV, Mermiden Koruma IV; gövde ve kafa. */
    @Test
    void buyuluSetler() {
        double[] base = {0.36, 0.50, 0.60, 0.70};
        int[][] plan = {{4, 2, 4, 2, 5, 2}, {5, 2, 5, 2, 6, 3}, {6, 3, 7, 3, 7, 3}, {7, 3, 8, 4, 9, 4}};
        for (int i = 0; i < base.length; i++) {
            double[] worn = {base[i], BulletArmor.enchanted(base[i], 4, 0), BulletArmor.enchanted(base[i], 0, 4)};
            for (int j = 0; j < 3; j++) {
                double protection = Math.min(BulletArmor.CAP, worn[j]);
                assertEquals(plan[i][j * 2], DamageTable.shotsToKill(Gun.TK4, 2, HitZone.BODY, protection), i + " gövde " + j);
                assertEquals(plan[i][j * 2 + 1], DamageTable.shotsToKill(Gun.TK4, 2, HitZone.HEAD, protection), i + " kafa " + j);
            }
        }
    }

    /** Oyunun kendi zırh formülüyle elmas kılıç (7 hasar): 10, 11, 12 vuruş. */
    @Test
    void kilicaKarsi() {
        int[] plan = {10, 11, 12};
        for (BallisticSet set : BallisticSet.values()) {
            double armor = 0;
            for (Piece piece : Piece.values()) {
                armor += set.armor(piece);
            }
            double toughness = 4 * set.toughness();
            double left = 7 * (1 - Math.clamp(armor - 7 / (2 + toughness / 4), armor * 0.2, 20) / 25);
            assertEquals(plan[set.ordinal()], (int) Math.ceil(20 / left), set.name());
        }
    }

    @Test
    void setBedelleri() {
        Map<String, Integer> one = total(BallisticSet.ONE);
        assertEquals(Map.of("barrelworks:steel", 17, "barrelworks:ballistic_fabric", 10, "minecraft:diamond", 4), one);
        assertEquals(Map.of("barrelworks:steel", 8, "minecraft:diamond", 8), total(BallisticSet.TWO));
        assertEquals(Map.of("minecraft:netherite_scrap", 8, "minecraft:diamond", 8), total(BallisticSet.THREE));
        assertEquals(2, Bench.get("ballistic_helmet_1").tier());
        assertEquals(2, Bench.get("ballistic_helmet_2").tier());
        assertEquals(3, Bench.get("ballistic_helmet_3").tier());
        assertEquals("barrelworks:ballistic_boots_2", Bench.get("ballistic_boots_3").base());
    }

    private static Map<String, Integer> total(BallisticSet set) {
        Map<String, Integer> all = new HashMap<>();
        for (Piece piece : Piece.values()) {
            for (Bench.Cost cost : Bench.get(set.item(piece)).costs()) {
                if (!cost.item().contains("ballistic_" + piece.key())) {
                    all.merge(cost.item(), cost.count(), Integer::sum);
                }
            }
        }
        return all;
    }

    @Test
    void yavaslatma() {
        assertEquals(0, BallisticSet.ONE.slowdown());
        assertEquals(0.03, BallisticSet.TWO.slowdown());
        assertEquals(0.06, BallisticSet.THREE.slowdown());
    }

    @Test
    void kanama() {
        assertFalse(Bleeding.starts(6));
        assertTrue(Bleeding.starts(6.01));
        float health = 10;
        int harms = 0;
        for (int left = Bleeding.TICKS; left > 0; left--) {
            if (Bleeding.due(left)) {
                health -= Bleeding.harm(health);
                harms++;
            }
        }
        assertEquals(5, harms);
        assertEquals(5, health);
        assertEquals(0, Bleeding.harm(1));
        assertEquals(0, Bleeding.harm(0.4F));
        assertEquals(0.5F, Bleeding.harm(1.5F));
    }

    @Test
    void onarim() {
        assertEquals(0, Repairs.steel(0, 400));
        assertEquals(1, Repairs.steel(1, 400));
        assertEquals(2, Repairs.steel(101, 400));
        assertEquals(4, Repairs.steel(400, 400));
        assertEquals(0, Repairs.after(400, 400, 4));
        assertEquals(200, Repairs.after(400, 400, 2));
        assertEquals(0, Repairs.after(90, 400, 1));
        assertEquals(3000, Gun.TK4.life());
    }
}
