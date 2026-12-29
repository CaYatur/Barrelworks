package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BombTest {
    @Test
    void parcaBombasi() {
        assertEquals(26, Bomb.frag(0));
        assertEquals(0, Bomb.frag(8));
        assertTrue(Bomb.frag(3.8) >= 20, "zırhsız oyuncuyu üç buçuk blokta öldürür");
        assertTrue(Bomb.frag(5) < 20 && Bomb.frag(5) > 10);
    }

    @Test
    void sersemletme() {
        assertEquals(1, Bomb.flash(0, 1, false), 1e-9);
        assertEquals(0, Bomb.flash(2, 1, true));
        assertEquals(0, Bomb.flash(18, 1, false));
        assertTrue(Bomb.flash(4, -1, false) < 0.1, "sırtı dönük olan az etkilenir");
        assertTrue(Bomb.flash(4, 0.2, false) < Bomb.flash(4, 1, false));
    }

    @Test
    void sisIkiYandanAyniGorunur() {
        SmokeCloud cloud = new SmokeCloud(0, 0, 0, Bomb.SMOKE_RADIUS, 60, Bomb.SMOKE_TICKS);
        double there = SmokePuffs.clarity(cloud, 60, -14, 1.6, 0, 14, 1.6, 0);
        double back = SmokePuffs.clarity(cloud, 60, 14, 1.6, 0, -14, 1.6, 0);
        assertTrue(there < 0.02, "bulutun öbür yanı görünmez: " + there);
        assertEquals(there, back, 0.01);
        assertEquals(1, SmokePuffs.clarity(cloud, 60, -14, 12, 0, 14, 12, 0), 1e-9);
        assertEquals(1, SmokePuffs.clarity(cloud, Bomb.SMOKE_TICKS + 1, -14, 1.6, 0, 14, 1.6, 0), 1e-9);
    }

    @Test
    void taretKisaYoldanDoner() {
        assertEquals(-9 + 175, Turret.turn(175, 90, 9), 1e-9);
        assertEquals(184, Turret.turn(175, -170, 9), 1e-9);
        assertEquals(-170 + 360, Turret.turn(188, -170, 9), 1e-9);
        assertEquals(15, Turret.off(175, -170), 1e-9);
    }
}
