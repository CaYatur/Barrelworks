package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FieldGearTest {
    @Test
    void bicakYalnizArkadanFazlaVurur() {
        // Yönü 0 olan canlı +z'ye bakar.
        assertTrue(Backstab.behind(0, 0, -1));
        assertTrue(Backstab.behind(0, 0.8, -1));
        assertFalse(Backstab.behind(0, 0, 1));
        assertFalse(Backstab.behind(0, 1, 0));
        assertTrue(Backstab.behind(90, 1, 0));
        assertFalse(Backstab.behind(0, 0, 0));
    }

    @Test
    void parasutYavasIndirirEgilinceHizlanir() {
        assertEquals(0.25, settle(false), 0.02);
        assertEquals(0.55, settle(true), 0.03);
        // Yukarı fırlatılan oyuncuyu aşağı çekmez.
        assertEquals(0.3, Canopy.fall(0.3, false));
    }

    /** Oyunun yerçekimi ve sürtünmesiyle birlikte oturan düşüş hızı. */
    private static double settle(boolean dive) {
        double speed = -3;
        for (int i = 0; i < 100; i++) {
            speed = Canopy.fall((speed - 0.08) * 0.98, dive);
        }
        return -speed;
    }

    @Test
    void kamuflajDuraniDahaIyiGizler() {
        assertEquals(1, Camouflage.visibility(0, 0));
        assertEquals(0.35, Camouflage.visibility(3, 0), 1e-9);
        assertEquals(0.65, Camouflage.visibility(3, 0.28), 1e-9);
        assertTrue(Camouflage.visibility(1, 0) > Camouflage.visibility(2, 0));
    }

    @Test
    void onarimSetiUcteBiriGetirir() {
        assertEquals(1900, Repairs.kit(2900, 3000));
        assertEquals(0, Repairs.kit(500, 3000));
    }

    @Test
    void boyalarinAnahtariTekrarEtmez() {
        for (Paint paint : Paint.values()) {
            assertEquals(paint, Paint.parse(paint.key()));
        }
        assertEquals(Paint.NONE, Paint.parse("yok"));
    }
}
