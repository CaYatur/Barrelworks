package com.cayadev.barrelworks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.RangeScore.Entry;
import java.util.List;
import org.junit.jupiter.api.Test;

class RangeScoreTest {
    @Test
    void puanlar() {
        assertEquals(10, RangeScore.points(HitZone.BODY, 8));
        assertEquals(25, RangeScore.points(HitZone.HEAD, 10));
        assertEquals(35, RangeScore.points(HitZone.HEAD, 30));
        assertEquals(10, RangeScore.points(HitZone.LIMB, 20));
        assertEquals(1200, RangeScore.LENGTH);
    }

    @Test
    void panodaBesKisiKalir() {
        List<Entry> board = List.of();
        for (int i = 1; i <= 7; i++) {
            board = RangeScore.add(board, "oyuncu" + i, i * 10);
        }
        assertEquals(List.of(new Entry("oyuncu7", 70), new Entry("oyuncu6", 60), new Entry("oyuncu5", 50), new Entry("oyuncu4", 40), new Entry("oyuncu3", 30)), board);
        assertEquals(board, RangeScore.add(board, "oyuncu5", 45));
        assertEquals("oyuncu3", RangeScore.add(board, "oyuncu3", 90).get(0).name());
        assertEquals(5, RangeScore.add(board, "oyuncu3", 90).size());
        assertEquals(board, RangeScore.add(board, "yeni", 0));
    }
}
