package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TickClockTest {
    @Test
    void takilanSunucuAyniZamaniIkiKezSaymaz() {
        TickClock clock = new TickClock();
        clock.tick(21);
        for (int i = 0; i < 20; i++) {
            clock.tick(0.02);
        }
        // Yirmi bir tick'lik takılma ve arkasından bir anda yetişen yirmi tick: toplam yaklaşık yirmi bir.
        assertEquals(21.4, clock.now(), 0.01);
        clock.tick(1);
        assertEquals(22.4, clock.now(), 0.01);
    }

    @Test
    void hizlandirilanSunucudaHerTickSayilir() {
        TickClock clock = new TickClock();
        for (int i = 0; i < 100; i++) {
            clock.tick(0.1);
        }
        assertEquals(100, clock.now(), 1e-9);
    }
}
