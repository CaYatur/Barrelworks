package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cayadev.barrelworks.core.Bench.Cost;
import com.cayadev.barrelworks.core.Bench.Group;
import com.cayadev.barrelworks.core.Bench.Recipe;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Planda onaylanan tarifler. */
final class BenchTest {
    private static int cost(Recipe recipe, String item) {
        return recipe.costs().stream().filter(cost -> cost.item().endsWith(":" + item)).mapToInt(Cost::count).sum();
    }

    /** kademe, namlu, mekanizma, çelik, elmas, hurda */
    @Test
    void silahTarifleriPlandakiGibi() {
        Map<Gun, int[]> plan = new HashMap<>();
        plan.put(Gun.NT9, new int[] {1, 1, 1, 2, 0, 0});
        plan.put(Gun.PG12, new int[] {1, 2, 1, 3, 0, 0});
        plan.put(Gun.HM9, new int[] {2, 1, 1, 6, 0, 0});
        plan.put(Gun.VX45, new int[] {2, 1, 2, 7, 1, 0});
        plan.put(Gun.BARON, new int[] {2, 1, 1, 5, 1, 0});
        plan.put(Gun.TK4, new int[] {2, 2, 2, 8, 2, 0});
        plan.put(Gun.KZ47, new int[] {2, 2, 2, 9, 3, 0});
        plan.put(Gun.DM14, new int[] {3, 3, 2, 9, 4, 1});
        plan.put(Gun.KX338, new int[] {3, 4, 2, 10, 6, 2});
        plan.put(Gun.LT60, new int[] {3, 3, 3, 13, 4, 2});
        plan.put(Gun.RK7, new int[] {3, 3, 2, 11, 0, 2});
        plan.put(Gun.RV44, new int[] {1, 1, 1, 4, 0, 0});
        plan.put(Gun.LK30, new int[] {1, 2, 1, 4, 0, 0});
        plan.put(Gun.YS12, new int[] {3, 2, 3, 10, 3, 1});
        plan.put(Gun.FS45, new int[] {3, 2, 2, 9, 3, 1});
        plan.put(Gun.BL40, new int[] {3, 2, 1, 8, 0, 1});
        plan.forEach((gun, want) -> {
            Recipe recipe = Bench.get("gun_" + gun.key());
            assertNotNull(recipe, gun.name());
            assertEquals(want[0], recipe.tier(), gun.name());
            assertEquals(want[1], cost(recipe, "gun_barrel"), gun.name());
            assertEquals(want[2], cost(recipe, "gun_action"), gun.name());
            assertEquals(want[3], cost(recipe, "steel"), gun.name());
            assertEquals(want[4], cost(recipe, "diamond"), gun.name());
            assertEquals(want[5], cost(recipe, "netherite_scrap"), gun.name());
        });
        assertEquals(4, cost(Bench.get("gun_pg12"), "planks"));
        assertEquals(6, cost(Bench.get("gun_kz47"), "planks"));
        assertEquals(2, cost(Bench.get("gun_hm9"), "gold_ingot"));
        assertEquals(1, cost(Bench.get("gun_dm14"), "attach_scope_2x"));
        assertEquals(1, cost(Bench.get("gun_kx338"), "attach_scope_4x"));
        assertEquals(2, cost(Bench.get("gun_rk7"), "blaze_rod"));
        assertEquals(plan.size(), Bench.of(Group.GUN).size());
    }

    /** adet, bakır, barut */
    @Test
    void mermiTarifleriPlandakiGibi() {
        Map<Ammo, int[]> plan = Map.of(Ammo.NINE_MM, new int[] {20, 1, 1}, Ammo.HEAVY, new int[] {16, 2, 1}, Ammo.NATO_556, new int[] {15, 2, 1},
                Ammo.WARSAW_762, new int[] {10, 3, 1}, Ammo.SHELL, new int[] {6, 0, 1}, Ammo.MAGNUM_338, new int[] {5, 2, 2}, Ammo.ROCKET, new int[] {1, 0, 0});
        plan.forEach((ammo, want) -> {
            Recipe recipe = Bench.get(ammo.item());
            assertEquals(want[0], recipe.count(), ammo.name());
            assertEquals(want[1], cost(recipe, "copper_ingot"), ammo.name());
            assertEquals(want[2], cost(recipe, "gunpowder"), ammo.name());
        });
        assertEquals(3, cost(Bench.get("rk7_rocket"), "steel"));
        assertEquals(1, cost(Bench.get("rk7_rocket"), "tnt"));
    }

    @Test
    void mermiCesitleriSiradanMermidenYapilir() {
        for (Ammo ammo : Ammo.values()) {
            for (Round round : Round.values()) {
                Recipe recipe = Bench.get(round.item(ammo));
                if (round == Round.BALL) {
                    assertNotNull(recipe);
                } else if (ammo.varied()) {
                    assertEquals(recipe.count(), cost(recipe, ammo.item()), round.item(ammo));
                    assertTrue(recipe.tier() >= 2);
                } else {
                    assertEquals(null, recipe);
                }
            }
        }
    }

    /** Her silahın mermisi, silahın kendi kademesinde yapılabilir. */
    @Test
    void silahinMermisiAyniKademede() {
        for (Gun gun : Gun.values()) {
            Recipe recipe = Bench.get("gun_" + gun.key());
            if (recipe != null) {
                assertTrue(Bench.get(gun.ammo().item()).tier() <= recipe.tier(), gun.name());
            }
        }
    }

    /** Kovandan dönen bakır, mermiye giden bakırdan hep azdır; sonsuz kaynak olmaz. */
    @Test
    void kovanBakiriTamGeriVermez() {
        Recipe casings = Bench.get("copper_from_casings");
        double back = (double) casings.count() / cost(casings, "casing");
        for (Ammo ammo : Ammo.values()) {
            if (ammo.varied()) {
                Recipe recipe = Bench.get(ammo.item());
                assertTrue(back < 0.7 * cost(recipe, "copper_ingot") / recipe.count(), ammo.name());
            }
        }
    }

    @Test
    void kademeBedelleri() {
        assertEquals(3, Bench.upgrade(1).size());
        assertEquals(3, Bench.upgrade(2).size());
        assertTrue(Bench.upgrade(3).isEmpty());
        HashSet<String> ids = new HashSet<>();
        Bench.all().forEach(recipe -> assertTrue(ids.add(recipe.id()) && recipe.tier() >= 1 && recipe.tier() <= Bench.TIERS, recipe.id()));
    }

    @Test
    void enCokKacKez() {
        Recipe recipe = Bench.get("gun_barrel");
        assertEquals(2, Bench.times(recipe.costs(), item -> 8));
        assertEquals(0, Bench.times(recipe.costs(), item -> 2));
    }
}
