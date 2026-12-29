package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import org.junit.jupiter.api.Test;

/** Mermi çeşitleri: hangisi neye karşı iyi. */
final class RoundTest {
    private static double body(Round round, double protection) {
        return DamageTable.bullet(Gun.TK4, 0, HitZone.BODY) * round.damage() * round.passes(Ammo.NATO_556, protection);
    }

    @Test
    void zirhDeliciYalnizAgirZirhaIyidir() {
        assertTrue(body(Round.AP, 0) < body(Round.BALL, 0));
        assertTrue(body(Round.AP, 0.18) < body(Round.BALL, 0.18));
        for (double set : new double[] {0.50, 0.60, 0.70}) {
            assertTrue(body(Round.AP, set) > body(Round.BALL, set), "set " + set);
        }
        // En iyi set zırh deliciyle de beş mermi dayanır.
        assertEquals(5, DamageTable.shotsToKill(Gun.TK4, Round.AP, 0, HitZone.BODY, 0.70));
        assertEquals(7, DamageTable.shotsToKill(Gun.TK4, Round.BALL, 0, HitZone.BODY, 0.70));
    }

    @Test
    void dagilanUcluZirhsizaIyidir() {
        assertEquals(1.25, body(Round.HOLLOW, 0) / body(Round.BALL, 0), 1e-9);
        for (double set : new double[] {0.50, 0.60, 0.70}) {
            assertTrue(body(Round.HOLLOW, set) < body(Round.BALL, set), "set " + set);
        }
        assertEquals(2, DamageTable.shotsToKill(Gun.TK4, Round.HOLLOW, 0, HitZone.BODY, 0));
    }

    @Test
    void izliSiradanGibiVurur() {
        assertEquals(body(Round.BALL, 0.36), body(Round.TRACER, 0.36), 1e-9);
        assertTrue(Round.AP.power(Ammo.NATO_556) > Ammo.NATO_556.power() && Round.HOLLOW.power(Ammo.NATO_556) < Ammo.NATO_556.power());
    }

    @Test
    void doldurmaIstenenCesidiSecer() {
        GunState state = GunState.defaultFor(Gun.TK4).withPick(Round.AP);
        assertEquals(Round.AP, AmmoRules.choose(Gun.TK4, state, false, new int[] {5, 3, 0, 0}));
        assertEquals(Round.BALL, AmmoRules.choose(Gun.TK4, state, false, new int[] {5, 0, 0, 9}), "istenen yoksa silahtaki");
        assertEquals(Round.TRACER, AmmoRules.choose(Gun.TK4, state, false, new int[] {0, 0, 0, 9}));
        assertEquals(null, AmmoRules.choose(Gun.TK4, state, false, new int[4]));
        assertEquals(Round.AP, AmmoRules.choose(Gun.TK4, state, true, new int[4]));
        assertEquals(Round.BALL, AmmoRules.choose(Gun.PG12, GunState.defaultFor(Gun.PG12).withPick(Round.AP), true, new int[4]));
    }

    @Test
    void cesitDegisinceSilahBosalir() {
        GunState full = GunState.defaultFor(Gun.TK4);
        assertEquals(31, full.totalRounds());
        GunState swapped = AmmoRules.unloaded(full, Round.HOLLOW);
        assertEquals(0, swapped.totalRounds());
        assertEquals(Round.HOLLOW, swapped.round());
        assertEquals(full, AmmoRules.unloaded(full, Round.BALL));
    }

    @Test
    void siradakiCesitYalnizElindekiler() {
        GunState state = GunState.defaultFor(Gun.TK4);
        assertEquals(Round.HOLLOW, AmmoRules.next(Gun.TK4, state, false, new int[] {0, 0, 4, 0}));
        assertEquals(Round.BALL, AmmoRules.next(Gun.TK4, state.withPick(Round.HOLLOW), false, new int[] {0, 0, 4, 0}), "silahtaki çeşide dönülür");
        assertEquals(Round.BALL, AmmoRules.next(Gun.TK4, state, false, new int[4]));
        assertEquals(Round.AP, AmmoRules.next(Gun.TK4, state, true, new int[4]));
    }

    @Test
    void cesitVePilHerDegisimdeKorunur() {
        GunState state = GunState.defaultFor(Gun.TK4).withRound(Round.AP).withPick(Round.TRACER).withFired(12).withCharge(40);
        GunState after = state.consumeRound(Gun.TK4).withMag(Gun.TK4, Attachment.Mag.EXTENDED).withFireMode(FireMode.SEMI).withOptic(Attachment.Optic.HOLO).withAmmo(4, true);
        assertEquals(Round.AP, after.round());
        assertEquals(Round.TRACER, after.pick());
        assertEquals(12, after.fired());
        assertEquals(40, after.charge());
    }

    @Test
    void toplamaSilahlarZayiftir() {
        assertEquals(4, DamageTable.shotsToKill(Gun.BT1, 0, HitZone.BODY, 0));
        assertEquals(2, DamageTable.shotsToKill(Gun.CT2, 0, HitZone.BODY, 0));
        assertEquals(1, Gun.BT1.clip());
        assertEquals(2, Gun.CT2.clip());
        assertTrue(!Gun.BT1.takesParts() && !Gun.CT2.supportsSuppressor() && !Gun.CT2.supportsUnderbarrel());
    }
}
