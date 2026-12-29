package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Optic;
import org.junit.jupiter.api.Test;

/** Atış hızı, sapma, cephane ve doldurma hesabı. */
final class GunTest {
    private static int shotsInMinute(Gun gun) {
        FireClock clock = FireClock.client();
        int shots = 0;
        for (int tick = 0; tick < 1200; tick++) {
            while (clock.ready(tick)) {
                clock.fired(tick, gun.ticksPerShot());
                shots++;
            }
        }
        return shots;
    }

    @Test
    void silahlarYazanHizdaAtar() {
        for (Gun gun : Gun.values()) {
            assertEquals(gun.rpm(), shotsInMinute(gun), 2, gun.name());
        }
    }

    @Test
    void sunucuGecikenAtislariYutmazHileyeIzinVermez() {
        // İstemci tam hızda atar, paketler 2 tick topluca gecikir.
        FireClock client = FireClock.client();
        FireClock server = FireClock.server();
        double interval = Gun.TK4.ticksPerShot();
        int sent = 0;
        int taken = 0;
        for (int tick = 0; tick < 200; tick++) {
            if (client.ready(tick)) {
                client.fired(tick, interval);
                sent++;
                int arrives = tick / 3 * 3 + 2;
                if (server.ready(arrives)) {
                    server.fired(arrives, interval);
                    taken++;
                }
            }
        }
        assertEquals(sent, taken);
        // Her tick ateş isteyen hileli istemci yine silahın hızını aşamaz.
        FireClock cheat = FireClock.server();
        int cheated = 0;
        for (int tick = 0; tick < 1200; tick++) {
            for (int i = 0; i < 5; i++) {
                if (cheat.ready(tick)) {
                    cheat.fired(tick, interval);
                    cheated++;
                }
            }
        }
        assertTrue(cheated <= Gun.TK4.rpm() + 3, "hileli atış " + cheated);
    }

    @Test
    void nisangahGercekSapmayiIzler() {
        GunState tk4 = GunState.defaultFor(Gun.TK4);
        double hip = SpreadModel.degrees(Gun.TK4, tk4, 0, 0, true, false, false, 0);
        double crouch = SpreadModel.degrees(Gun.TK4, tk4, 0, 0, true, true, false, 0);
        double ads = SpreadModel.degrees(Gun.TK4, tk4, 1, 0, true, false, false, 0);
        double run = SpreadModel.degrees(Gun.TK4, tk4, 0, 0.28, true, false, true, 0);
        double spray = SpreadModel.degrees(Gun.TK4, tk4, 0, 0, true, false, false, 1);
        assertTrue(ads < crouch * 0.5, "eğilmek nişan almanın yerini tutmaz");
        assertTrue(crouch < hip && hip < spray && spray < run);
        double bloom = 0;
        for (int i = 0; i < 20; i++) {
            bloom = SpreadModel.afterShot(Gun.TK4, bloom);
        }
        assertTrue(bloom <= 1);
        assertEquals(0, SpreadModel.decay(bloom, 40), 1e-9);
    }

    @Test
    void desenVeDoldurmaAnlariTutarli() {
        for (Gun gun : Gun.values()) {
            for (int i = 0; i < 80; i++) {
                assertTrue(Math.abs(RecoilPattern.yaw(gun, i)) <= 1);
                assertTrue(RecoilPattern.pitch(gun, i) > 0.3 && RecoilPattern.pitch(gun, i) <= 1.2);
            }
            for (boolean tactical : new boolean[] {true, false}) {
                ReloadTimeline line = ReloadTimeline.of(gun, tactical);
                assertTrue(line.in() < 1 && (line.out() < line.in() || line.out() > 1), gun.name());
                assertFalse(line.chambers() && line.chamber() < line.in(), gun.name());
            }
        }
    }

    /** Ateş etmek ve doldurmak mermi yaratmaz, yok etmez: silahtaki, yedekteki ve atılan toplam hep aynıdır. */
    @Test
    void mermiKaybolmazCogalmaz() {
        for (Gun gun : Gun.values()) {
            for (Mag mag : Mag.values()) {
                GunState state = GunState.defaultFor(gun).withMag(gun, mag);
                int reserve = 53;
                int fired = 0;
                int all = state.totalRounds() + reserve;
                for (int step = 1; step < 400; step++) {
                    if (state.totalRounds() == 0 || step % 7 == 0) {
                        if (AmmoRules.canReload(gun, state, false, reserve)) {
                            int taken = gun.shellByShell() ? 1 : AmmoRules.take(gun, state, false, reserve);
                            int before = state.totalRounds();
                            state = gun.shellByShell() ? state.addOneShell(gun) : state.reloaded(gun, taken);
                            assertEquals(before + taken, state.totalRounds(), gun + " " + mag);
                            reserve -= taken;
                        }
                    } else {
                        int before = state.totalRounds();
                        state = state.consumeRound(gun);
                        assertEquals(before - 1, state.totalRounds(), gun + " " + mag);
                        fired++;
                    }
                    assertTrue(state.totalRounds() <= state.effectiveClip(gun) + (gun.chamberable() ? 1 : 0));
                    assertEquals(all, state.totalRounds() + reserve + fired, gun + " " + mag);
                }
                assertEquals(0, reserve, gun.name());
            }
        }
    }

    @Test
    void doldurmaKurallari() {
        GunState full = GunState.defaultFor(Gun.NT9);
        assertEquals(16, full.totalRounds());
        assertFalse(AmmoRules.canReload(Gun.NT9, full, true, 64));
        // Boş silah şarjör kadar alır, namluda mermi varken bir fazlası sığar.
        GunState empty = full.withAmmo(0, false);
        assertEquals(15, empty.room(Gun.NT9));
        assertEquals(16, empty.reloaded(Gun.NT9, 15).withAmmo(0, true).reloaded(Gun.NT9, 15).totalRounds());
        assertEquals(4, empty.reloaded(Gun.NT9, 4).totalRounds());
        assertTrue(empty.reloaded(Gun.NT9, 4).chambered());
        assertFalse(AmmoRules.canReload(Gun.NT9, empty, false, 0));
        assertTrue(AmmoRules.canReload(Gun.NT9, empty, true, 0));
        assertEquals(3, AmmoRules.take(Gun.NT9, empty, false, 3));
        // Kayıttan namlusu boş gelen silah da bedava mermi vermez.
        assertEquals(4, empty.withAmmo(5, false).consumeRound(Gun.NT9).totalRounds());
        assertEquals(1, GunState.defaultFor(Gun.RK7).totalRounds());
    }

    @Test
    void hazirNisanlar() {
        for (Gun gun : Gun.values()) {
            Optic expected = gun == Gun.DM14 ? Optic.SCOPE_2X : gun == Gun.KX338 ? Optic.SCOPE_4X : Optic.IRON;
            assertEquals(expected, gun.defaultOptic(), gun.name());
            assertTrue(gun.supportsOptic(gun.defaultOptic()));
            assertEquals(gun, Gun.parse(gun.key()));
        }
    }
}
