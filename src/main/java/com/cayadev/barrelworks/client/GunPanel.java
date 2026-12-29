package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Round;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Elde silah varken eşya çubuğunun sağındaki mermi göstergesi. Eşya çubuğuna, canlara ve yemek çubuğuna hiçbir arayüz
 * ölçeğinde değmez; yer kalmazsa onların üstüne çıkar.
 */
final class GunPanel {
    /** Eşya çubuğunun yarısı, yan el gözü ve vuruş göstergesi. */
    private static final int TAKEN = 91 + 29;
    private static final int GAP = 6;

    /** @param reserve envanterdeki yedek mermi, sınırsızsa -1 */
    record Ammo(String name, String mode, Gun gun, GunState state, int reserve, float reload, int gained, float gainedAge, String keys) {
    }

    private GunPanel() {
    }

    /** Mermi çeşidinin ucunun rengi, eşyanın resmindekiyle aynı. */
    static int tip(Round round) {
        return switch (round) {
            case BALL -> 0xFFB87345;
            case AP -> 0xFF3AA85C;
            case HOLLOW -> 0xFFE2E4E8;
            case TRACER -> 0xFFFF562C;
        };
    }

    private static int free(int w) {
        return w / 2 - TAKEN - GAP;
    }

    // --- Silah

    /** Silah paneli sığmıyorsa eşya çubuğunun sağ üstüne çıkar. */
    private static int[] corner(int w, int h, int width) {
        boolean beside = free(w) >= width;
        return new int[] {w - 4, beside ? h - 3 : h - 56};
    }

    /** Arkası sola doğru erir, sahneyi kapatmaz. */
    private static void back(GuiGraphicsExtractor g, int x, int y, int width, int bottom) {
        int fade = 40;
        for (int i = 0; i < fade; i += 2) {
            g.fill(x + i, y, x + i + 2, bottom, 176 * (i + 2) / fade << 24 | 0x0E1319);
        }
        g.fill(x + fade, y, x + width, bottom, 176 << 24 | 0x0E1319);
    }

    static void gun(GuiGraphicsExtractor g, Font font, int w, int h, Ammo ammo, float time) {
        Gun gun = ammo.gun();
        GunState state = ammo.state();
        int width = Math.clamp(free(w), 82, 112);
        int[] at = corner(w, h, width);
        int right = at[0];
        int bottom = at[1];
        int x = right - width;
        int y = bottom - 36;
        int clip = state.effectiveClip(gun);
        int loaded = state.loaded();
        boolean reloading = ammo.reload() >= 0;
        boolean empty = state.totalRounds() == 0;
        boolean low = !gun.isLauncher() && loaded <= Math.max(1, clip / 4);
        float blink = 0.55F + 0.45F * (float) Math.sin(time * 0.45F);
        int color = reloading ? GunUi.DIM : empty ? GunUi.mix(0xFF8A2A2A, GunUi.BAD, blink) : low ? GunUi.WARN : GunUi.TEXT;

        back(g, x, y, width, bottom);
        g.fill(right - 1, y, right, bottom, reloading ? GunUi.WARN : empty ? GunUi.BAD : GunUi.ACCENT);

        // Üst satır: silahın adı veya ne yapmak gerektiği
        String line = state.round() == Round.BALL ? ammo.name() : GunUi.tr("barrelworks.round.short." + state.round().key()) + "  " + ammo.name();
        int lineColor = GunUi.DIM;
        if (reloading) {
            line = GunUi.tr("barrelworks.hud.reloading");
            lineColor = GunUi.WARN;
        } else if (empty) {
            line = ammo.reserve() == 0 ? GunUi.tr(gun.isLauncher() ? "barrelworks.hud.no_rocket" : "barrelworks.hud.no_ammo") : GunUi.tr("barrelworks.hud.press_reload", ammo.keys());
            lineColor = GunUi.BAD;
        }
        if (!reloading && ammo.reserve() >= 0 && BarrelworksConfig.GUN_WEAR.get()) {
            int life = Math.max(0, 100 - 100 * state.fired() / gun.life());
            if (state.jammed(gun)) {
                line = GunUi.tr("barrelworks.hud.jammed");
                lineColor = GunUi.BAD;
            } else if (life <= 15 && !empty) {
                line = GunUi.tr("barrelworks.hud.worn", life);
                lineColor = GunUi.WARN;
            }
        }
        GunUi.right(g, font, GunUi.fit(font, line, width - 10), right - 5, y + 3, lineColor, true);

        // Yedek: sağda mermi simgesi ve sayısı
        int spareX = right - 24;
        if (ammo.reserve() < 0) {
            GunUi.endless(g, right - 15, y + 20, GunUi.WARN);
        } else {
            String spare = String.valueOf(ammo.reserve());
            int spareColor = ammo.reserve() == 0 ? GunUi.BAD : GunUi.TEXT;
            GunUi.right(g, font, spare, right - 5, y + 19, spareColor, true);
            int iconX = right - 5 - font.width(spare) - 9;
            boolean dark = ammo.reserve() == 0;
            int tip = gun.isLauncher() || gun.ammo() == com.cayadev.barrelworks.core.Ammo.SHELL ? 0xFFC0392F : tip(state.pick());
            int body = gun.isLauncher() ? 0xFF6F7B48 : 0xFFD9B44A;
            GunUi.round(g, iconX + 2, y + 19, dark ? 0xFF6A3A3A : tip, dark ? 0xFF4A3030 : body);
            spareX = iconX - 1;
        }
        g.fill(spareX - 3, y + 16, spareX - 2, y + 28, 0x60FFFFFF);
        if (ammo.gained() > 0 && ammo.gainedAge() < 40) {
            // Envantere yeni giren mermi
            float fade = Math.min(1, (40 - ammo.gainedAge()) / 12F);
            GunUi.right(g, font, "+" + ammo.gained(), right - 5, y - 10 - Math.round(Math.min(6, ammo.gainedAge() / 2)), GunUi.alpha(GunUi.GOOD, fade), true);
        }

        // Ortada iki kat büyük mermi sayısı
        // Namludaki son mermi "0 +1" değil, düz 1 yazar
        boolean last = loaded == 0 && state.chambered();
        String big = last ? "1" : String.valueOf(loaded);
        String tail = state.chambered() && !last ? "+1" : "";
        int small = font.width("/" + clip);
        int numberRight = spareX - 7 - small;
        GunUi.scaled(g, font, big, numberRight - font.width(big) * 2, y + 14, 2F, color);
        if (!tail.isEmpty()) {
            g.text(font, tail, numberRight + 1, y + 13, reloading ? GunUi.FAINT : GunUi.ACCENT, true);
        }
        g.text(font, "/" + clip, numberRight + 1, y + 22, GunUi.FAINT, true);

        // Altta şarjör: az mermide tek tek, çokta kesintisiz
        int barX = x + 6;
        int barW = width - 11;
        int barY = bottom - 5;
        if (reloading) {
            g.fill(barX, barY, barX + barW, barY + 3, 0xFF2A323C);
            g.fill(barX, barY, barX + Math.round(barW * Math.clamp(ammo.reload(), 0F, 1F)), barY + 3, GunUi.WARN);
        } else if (barW / clip >= 2) {
            for (int i = 0; i < clip; i++) {
                int a = barX + i * (barW + 1) / clip;
                int b = barX + (i + 1) * (barW + 1) / clip - 1;
                g.fill(a, barY, b, barY + 3, i < loaded ? color : 0xFF2A323C);
            }
        } else {
            g.fill(barX, barY, barX + barW, barY + 3, 0xFF2A323C);
            g.fill(barX, barY, barX + Math.round(barW * Math.min(1F, loaded / (float) clip)), barY + 3, color);
        }
    }

    /** Tuş ipuçları yalnız silah ilk ele alındığında, panelin üstünde kısa süre görünür. */
    static void hints(GuiGraphicsExtractor g, Font font, int w, int h, String text, float alpha) {
        int width = Math.clamp(free(w), 82, 112);
        int[] at = corner(w, h, width);
        if (alpha > 0.03F) {
            GunUi.right(g, font, text, at[0] - 5, at[1] - 48, GunUi.alpha(GunUi.DIM, alpha), true);
        }
    }
}
