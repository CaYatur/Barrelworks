package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.BulletArmor.Slot;
import com.cayadev.barrelworks.core.DamageTable.Set;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Planda onaylanan öldürme tablosu ve zırhın mermiye karşı hesabı. */
final class DamageTest {
    /** Yakından gövdeye: zırhsız, demir, elmas, netherit; sonra zırhsız kafaya. */
    private static final Map<Gun, int[]> TABLE = Map.of(
            Gun.NT9, new int[] {4, 5, 6, 6, 2},
            Gun.BARON, new int[] {2, 3, 3, 3, 1},
            Gun.HM9, new int[] {4, 5, 6, 6, 2},
            Gun.VX45, new int[] {5, 6, 7, 7, 3},
            Gun.TK4, new int[] {3, 3, 4, 4, 1},
            Gun.KZ47, new int[] {2, 3, 3, 3, 1},
            Gun.LT60, new int[] {3, 4, 4, 4, 2},
            Gun.DM14, new int[] {2, 2, 3, 3, 1},
            Gun.PG12, new int[] {1, 1, 2, 2, 1},
            Gun.KX338, new int[] {1, 1, 1, 1, 1});

    @Test
    void oldurmeTablosuPlandakiGibi() {
        TABLE.forEach((gun, expected) -> assertArrayEquals(expected, new int[] {
                DamageTable.shotsToKill(gun, 0, HitZone.BODY, Set.NONE.protection()),
                DamageTable.shotsToKill(gun, 0, HitZone.BODY, Set.IRON.protection()),
                DamageTable.shotsToKill(gun, 0, HitZone.BODY, Set.DIAMOND.protection()),
                DamageTable.shotsToKill(gun, 0, HitZone.BODY, Set.NETHERITE.protection()),
                DamageTable.shotsToKill(gun, 0, HitZone.HEAD, 0)}, gun.name()));
    }

    @Test
    void hasarMesafeyleAzalir() {
        for (Gun gun : Gun.values()) {
            if (gun.isLauncher()) {
                continue;
            }
            assertEquals(gun.damage(0), gun.damage(gun.nearBlocks()), 1e-9, gun.name());
            assertTrue(gun.damage(gun.farBlocks()) < gun.damage(0), gun.name());
            assertEquals(gun.damage(gun.farBlocks()), gun.damage(500), 1e-9, gun.name());
            assertTrue(gun.farBlocks() <= gun.range(), gun.name());
            double body = DamageTable.bullet(gun, 5, HitZone.BODY);
            assertTrue(DamageTable.bullet(gun, 5, HitZone.HEAD) > body && DamageTable.bullet(gun, 5, HitZone.LIMB) < body, gun.name());
        }
        assertEquals(30, DamageTable.rocket(0));
        assertEquals(15, DamageTable.rocket(3), 1e-9);
        assertEquals(0, DamageTable.rocket(6));
    }

    @Test
    void siradanSetlerinKorumasi() {
        // Oyunun kendi puanları: miğfer, göğüslük, pantolon, bot; sertlik
        double[][] sets = {{2, 6, 5, 2, 0}, {3, 8, 6, 3, 2}, {3, 8, 6, 3, 3}};
        Set[] names = {Set.IRON, Set.DIAMOND, Set.NETHERITE};
        for (int i = 0; i < sets.length; i++) {
            double[] s = sets[i];
            double[] p = new double[4];
            Slot[] slots = {Slot.HELMET, Slot.CHEST, Slot.LEGS, Slot.BOOTS};
            for (int k = 0; k < 4; k++) {
                p[k] = BulletArmor.piece(slots[k], s[k], s[4]);
            }
            for (HitZone zone : HitZone.values()) {
                assertEquals(names[i].protection(), BulletArmor.zone(zone, p[0], p[1], p[2], p[3]), 1e-9, names[i] + " " + zone);
            }
        }
        assertEquals(0, BulletArmor.piece(Slot.CHEST, 0, 0));
        assertTrue(BulletArmor.piece(Slot.CHEST, 3, 0) < 0.18, "deri demirden zayıf");
        assertEquals(BulletArmor.PIECE_CAP, BulletArmor.piece(Slot.CHEST, 40, 20), "başka modun zırhı sınırı aşamaz");
    }

    @Test
    void parcaYalnizKendiBolgesiniKorur() {
        assertEquals(0, BulletArmor.zone(HitZone.HEAD, 0, 0.3, 0.3, 0.3));
        assertEquals(0.3, BulletArmor.zone(HitZone.BODY, 0, 0.3, 0, 0), 1e-9);
        assertEquals(0.15, BulletArmor.zone(HitZone.LIMB, 0, 0, 0.3, 0), 1e-9);
    }

    @Test
    void buyulerVeDelme() {
        double netherite = Set.NETHERITE.protection();
        assertEquals(netherite + 0.08, BulletArmor.enchanted(netherite, 4, 0), 1e-9);
        assertEquals(netherite + 0.12, BulletArmor.enchanted(netherite, 0, 4), 1e-9);
        assertEquals(BulletArmor.CAP, BulletArmor.zone(HitZone.BODY, 0, 3, 0, 0), 1e-9);
        assertEquals(0.70, BulletArmor.passes(0.30, 0), 1e-9);
        assertEquals(0.805, BulletArmor.passes(0.30, 0.35), 1e-9);
        assertTrue(BulletArmor.passes(1, 0) >= 0.2 - 1e-9, "hiçbir zırh mermiyi tamamen durdurmaz");
    }

    @Test
    void mermiZirhiYavasYipratir() {
        assertEquals(6, BulletArmor.wear(528));
        assertEquals(1, BulletArmor.wear(55));
        assertTrue(BulletArmor.wearDue(1000, Long.MIN_VALUE));
        assertFalse(BulletArmor.wearDue(1199, 1000));
        assertTrue(BulletArmor.wearDue(1200, 1000));
        // Durmadan vurulan elmas göğüslük en az 15 dakika dayanır.
        int hits = (int) Math.ceil(528.0 / BulletArmor.wear(528));
        assertTrue(hits * BulletArmor.WEAR_EVERY >= 15 * 60 * 20 * 0.9);
    }

    @Test
    void vurusBolgeleri() {
        assertEquals(HitZone.HEAD, BallisticsMath.classifyHitZone(0, 1.8, 1.6));
        assertEquals(HitZone.BODY, BallisticsMath.classifyHitZone(0, 1.8, 1.0));
        assertEquals(HitZone.LIMB, BallisticsMath.classifyHitZone(0, 1.8, 0.3));
    }
}
