package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Siperin mermiyi zayıflatması. */
final class CoverTest {
    @Test
    void tekKalasDuvarinArkasi() {
        assertEquals(0.20, Cover.WOOD.behind(Ammo.NINE_MM), 1e-9);
        assertEquals(1 / 3.0, Cover.WOOD.behind(Ammo.HEAVY), 1e-9);
        assertEquals(0.50, Cover.WOOD.behind(Ammo.NATO_556), 1e-9);
        assertEquals(0.60, Cover.WOOD.behind(Ammo.WARSAW_762), 1e-9);
        assertEquals(0.75, Cover.WOOD.behind(Ammo.MAGNUM_338), 1e-9);
        assertTrue(Cover.WOOD.behind(Ammo.SHELL) < 0.1);
    }

    @Test
    void sertBlokHerMermiyiDurdurur() {
        for (Ammo ammo : Ammo.values()) {
            assertEquals(0, Cover.HARD.behind(ammo));
            assertEquals(0, Cover.left(ammo.power(), Cover.HARD.cost(0.01)));
        }
    }

    @Test
    void inceParcaAzYavaslatir() {
        double door = Cover.left(Ammo.NINE_MM.power(), Cover.WOOD.cost(3 / 16.0));
        assertEquals(0.85, door, 1e-9);
        assertTrue(Cover.LEAVES.behind(Ammo.NATO_556) > 0.8);
        assertTrue(Cover.CLOTH.behind(Ammo.NATO_556) > Cover.WOOD.behind(Ammo.NATO_556));
        assertEquals(0.0, Cover.left(Ammo.NATO_556.power(), Cover.WOOD.cost(2)), "iki kalas 5.56'yı durdurur");
    }
}
