package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cayadev.barrelworks.core.Attachment.Optic;
import org.junit.jupiter.api.Test;

/** Siperden destek, nefes tutma, silahın ömrü ve pilli dürbünler. */
class SteadyTest {
    /** Tabanı y=0'da, güneye (yaw 0, +z) bakan oyuncunun önünde z=0,5'te başlayan, verilen yükseklikte duvar. */
    private static boolean wall(double eye, double height) {
        return Bracing.rests(0, eye, 0, 0, (x, y, z) -> z >= 0.5 && z < 1.5 && y < height);
    }

    @Test
    void siperinUstuneDayanir() {
        assertTrue(wall(1.62, 1), "ayakta, tam blok");
        assertTrue(wall(1.27, 1), "çömelik, tam blok");
        assertTrue(wall(1.62, 1.5), "ayakta, çit");
        assertFalse(wall(1.62, 0.5), "basamak alçak kalır");
        assertFalse(wall(1.62, 2), "önü kapalı");
        assertFalse(Bracing.rests(0, 1.62, 0, 0, (x, y, z) -> y < 0), "açık alan");
    }

    @Test
    void koseyeDayanir() {
        // Güneye bakarken batı +x tarafında değil: soldaki ve sağdaki duvar kenarı da olur.
        assertTrue(Bracing.rests(0, 1.62, 0, 0, (x, y, z) -> x > 0.4 && z > 0.5));
        assertTrue(Bracing.rests(0, 1.62, 0, 0, (x, y, z) -> x < -0.4 && z > 0.5));
        assertFalse(Bracing.rests(0, 1.62, 0, 0, (x, y, z) -> x > 1 && z > 0.5));
    }

    @Test
    void destekPlandakiSayilar() {
        GunState state = GunState.defaultFor(Gun.TK4);
        double free = SpreadModel.degrees(Gun.TK4, state, 1, 0, true, false, false, 0);
        assertEquals(free * 0.5, SpreadModel.degrees(Gun.TK4, state, 1, 0, true, false, false, 0, true), 1e-9);
        double hip = SpreadModel.degrees(Gun.TK4, state, 0, 0, true, false, false, 0);
        assertEquals(hip, SpreadModel.degrees(Gun.TK4, state, 0, 0, true, false, false, 0, true), 1e-9);
        assertEquals(0.60, Bracing.RECOIL);
    }

    @Test
    void nefesDortSaniyeTutulur() {
        Breath breath = new Breath();
        double held = 0;
        while (held < 20) {
            breath.step(true, false, 0.01);
            if (!breath.holding()) {
                break;
            }
            held += 0.01;
        }
        assertEquals(4, held, 0.05);
        assertTrue(breath.spent());
        // Tuşa basılı tutmak yorgunluğu geçirmez, bırakınca toparlanır.
        breath.step(true, false, 1);
        assertFalse(breath.holding());
        for (int i = 0; i < 700; i++) {
            breath.step(false, false, 0.01);
        }
        assertFalse(breath.spent());
        assertEquals(1, breath.share(), 1e-9);
    }

    @Test
    void tutuncaDurur() {
        Breath breath = new Breath();
        double free = 0;
        for (int i = 0; i < 1000; i++) {
            breath.step(false, false, 0.01);
            free = Math.max(free, Math.hypot(breath.yaw(), breath.pitch()));
        }
        assertTrue(free > 0.08 && free < 0.25, "sallanma " + free);
        for (int i = 0; i < 100; i++) {
            breath.step(true, false, 0.01);
        }
        assertTrue(Math.hypot(breath.yaw(), breath.pitch()) < 0.001);
    }

    @Test
    void silahinOmru() {
        assertEquals(3000, Gun.TK4.life());
        GunState state = GunState.defaultFor(Gun.TK4);
        assertFalse(state.withFired(2999).jammed(Gun.TK4));
        assertTrue(state.withFired(3000).jammed(Gun.TK4));
        assertEquals(4, Repairs.steel(3000, Gun.TK4.life()));
    }

    @Test
    void pilliDurbun() {
        assertEquals(60, GunState.CHARGE);
        GunState state = GunState.defaultFor(Gun.KX338).withOptic(Optic.THERMAL_SCOPE);
        assertFalse(state.seesInDark());
        assertTrue(state.withCharge(1).seesInDark());
        assertFalse(GunState.defaultFor(Gun.KX338).withCharge(5).seesInDark());
        for (Optic optic : Optic.values()) {
            assertEquals(optic.key().equals("night_scope") || optic.key().equals("thermal_scope"), optic.powered());
        }
    }
}
