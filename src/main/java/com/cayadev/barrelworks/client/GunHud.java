package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.AmmoRules;
import com.cayadev.barrelworks.core.Breath;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Round;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Supply;
import com.cayadev.barrelworks.net.CombatEventPayload;
import com.cayadev.barrelworks.net.GunPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Silah tutarken ekranda duranlar: nişangâh, dürbün, isabet işareti, vurulunca ateşin yönü ve mermi paneli. */
public final class GunHud {
    private record DamageArc(double attackerX, double attackerZ, int ticksLeft, int maxTicks) {
        DamageArc ticked() {
            return new DamageArc(attackerX, attackerZ, ticksLeft - 1, maxTicks);
        }
    }

    private static final Identifier SCOPE_4X = Barrelworks.id("textures/fx/scope_4x.png");
    private static final Identifier SCOPE_8X = Barrelworks.id("textures/fx/scope_8x.png");

    private static final Identifier SCOPE_NIGHT = Barrelworks.id("textures/fx/scope_night.png");
    private static final Identifier SCOPE_THERMAL = Barrelworks.id("textures/fx/scope_thermal.png");

    private static GunPayload state = GunPayload.OFF;

    private static int hitTier = CombatEventPayload.HIT_BODY;
    private static int hitTicks = 0;

    private static final List<DamageArc> DAMAGE_ARCS = new ArrayList<>();

    private static final int HINT_TICKS = 100;
    /** Tuş ipucu her silah için bir kez gösterilir. */
    private static final Set<Gun> hinted = java.util.EnumSet.noneOf(Gun.class);
    /** Panel saati; oyuncu yeniden doğunca sıfırlanmaz. */
    private static int clock;
    private static Gun shownGun;
    private static int lastReserve;
    private static int gained;
    private static int gainedAt = -1000;
    private static int drawnAt = -1000;
    /** Sersemletici bombanın beyaz ekranı. */
    private static float flash;
    private static int flashTicks;
    private static int flashTotal = 1;

    private GunHud() {
    }

    static boolean isReloading() {
        return state.reload() >= 0;
    }

    static GunPayload state() {
        return state;
    }

    static void update(GunPayload next) {
        GunPayload before = state;
        state = next;
        GunAnimator.serverState(before, next);
    }

    static void handleCombatEvent(CombatEventPayload payload) {
        switch (payload.kind()) {
            case CombatEventPayload.KIND_HITMARKER -> {
                hitTier = payload.intA();
                hitTicks = hitTier == CombatEventPayload.HIT_KILL ? 16 : 11;
            }
            case CombatEventPayload.KIND_DAMAGE_DIR -> {
                DAMAGE_ARCS.add(new DamageArc(payload.realA(), payload.realB(), 26, 26));
                if (DAMAGE_ARCS.size() > 6) {
                    DAMAGE_ARCS.remove(0);
                }
            }
            case CombatEventPayload.KIND_FLASH -> {
                // Sönmekte olan parıltıyı daha zayıfı kısaltmaz.
                if (payload.realA() >= flashNow()) {
                    flash = (float) payload.realA();
                    flashTicks = flashTotal = payload.intA();
                }
            }
            case CombatEventPayload.KIND_SHOT_FX -> GunFx.shot(payload);
            case CombatEventPayload.KIND_BULLET_HOLE -> {
                BulletHoleDecals.add(payload);
                GunFx.impact(payload);
            }
            default -> {
            }
        }
    }

    /** Ekranın şu anki beyazlığı, 0..1. */
    public static float flashNow() {
        return flashTicks <= 0 ? 0 : flash * Math.min(1, (float) flashTicks / flashTotal * 1.45F);
    }

    static void clear() {
        flashTicks = 0;
        state = GunPayload.OFF;
        hinted.clear();
        hitTicks = 0;
        DAMAGE_ARCS.clear();
        GunAnimator.clear();
        GunFx.clear();
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        LocalPlayer lp = Minecraft.getInstance().player;
        if (lp == null || lp.isDeadOrDying() || lp.isSpectator()) {
            DAMAGE_ARCS.clear();
        }
        tickPanels(lp);
        flashTicks = Math.max(0, lp == null || lp.isDeadOrDying() ? 0 : flashTicks - 1);
        if (hitTicks > 0) {
            hitTicks--;
        }
        DAMAGE_ARCS.replaceAll(DamageArc::ticked);
        DAMAGE_ARCS.removeIf(arc -> arc.ticksLeft() <= 0);
    }

    @SubscribeEvent
    public static void onCrosshair(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && GunItem.of(player.getMainHandItem()) != null) {
            event.setCanceled(true);
        }
    }

    static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        int w = g.guiWidth();
        int h = g.guiHeight();
        int mx = w / 2;
        int my = h / 2;
        Font font = mc.font;
        float pt = delta.getGameTimeDeltaPartialTick(false);

        ItemStack heldStack = player.getMainHandItem();
        Gun held = GunItem.of(heldStack);
        GunState st = held == null ? null : GunItem.state(heldStack);
        float ads = GunAnimator.ads();

        boolean first = mc.options.getCameraType().isFirstPerson();
        if (first && held != null && st != null && st.optic().scopeOverlay() && ads > 0.85F) {
            renderScope(g, w, h, st, ads);
        } else if (held != null && ads < 0.45F && !isReloading()) {
            renderDynamicCrosshair(g, w, h, player, held, st, 1.0F - ads / 0.45F);
        }

        renderDamageArcs(g, player, mx, my);

        if (held != null && ads > 0.85F) {
            renderAim(g, font, w, h, st, first && st.optic().scopeOverlay());
        }

        if (hitTicks > 0) {
            renderHitmarker(g, w, h, pt);
        }

        if (!player.isSpectator() && held != null) {
            renderAmmo(g, font, w, h, player, heldStack, held, st, clock + pt);
        }
        if (flashNow() > 0) {
            g.fill(0, 0, w, h, Math.round(flashNow() * 255) << 24 | 0xFFFFFF);
        }
    }

    /** Nişandayken merkezin altında: kalan nefes, dürbünün pili ve silahın bir yere dayalı olduğu. */
    private static void renderAim(GuiGraphicsExtractor g, Font font, int w, int h, GunState st, boolean scope) {
        int y = h / 2 + Math.min(w, h) / 5;
        if (scope) {
            Breath breath = GunAnimator.breath();
            if (breath.holding() || breath.share() < 1) {
                bar(g, w, h, -21, y - h / 2F, 42, 3, 0x90101418);
                bar(g, w, h, -20, y - h / 2F + 1, Math.round(40 * (float) breath.share()), 1, breath.spent() ? GunUi.BAD : GunUi.ACCENT);
            } else {
                center(g, font, GunUi.tr("barrelworks.scope.breath", Minecraft.getInstance().options.keySprint.getTranslatedKeyMessage().getString()), w, y - 3, 0xB0FFFFFF);
            }
            y += 9;
            if (st.optic().powered()) {
                boolean on = st.charge() > 0;
                center(g, font, on ? GunUi.tr("barrelworks.scope.charge", st.charge()) : GunUi.tr("barrelworks.scope.no_redstone"), w, y, on ? 0xD0FFFFFF : GunUi.BAD);
                y += 11;
            }
        }
        if (GunAnimator.braced()) {
            center(g, font, GunUi.tr("barrelworks.scope.braced"), w, y, GunUi.GOOD);
        }
    }

    private static void center(GuiGraphicsExtractor g, Font font, String text, int w, int y, int color) {
        g.text(font, text, (w - font.width(text)) / 2, y, color, true);
    }

    /** Ekranın tam ortasına göre dikdörtgen; yarım noktalar kaymaz. */
    private static void bar(GuiGraphicsExtractor g, int w, int h, float x, float y, int bw, int bh, int color) {
        g.pose().pushMatrix();
        g.pose().translate(w / 2F + x, h / 2F + y);
        g.fill(0, 0, bw, bh, color);
        g.pose().popMatrix();
    }

    /** Çizgilerin arası, sunucunun mermiyi dağıtacağı gerçek dairedir. */
    private static void renderDynamicCrosshair(GuiGraphicsExtractor g, int w, int h, LocalPlayer player, Gun gun, GunState st, float alphaF) {
        int a = Math.clamp((int) (alphaF * 225), 0, 255);
        int col = (a << 24) | (st.hasLaser() ? 0xFF4444 : 0xF0FFF0);
        int sh = (a / 2) << 24;
        double fov = Math.toRadians(Minecraft.getInstance().options.fov().get());
        double radius = Math.tan(Math.toRadians(GunAnimator.spread(player, gun, st))) / Math.tan(fov / 2) * h / 2;
        float gap = (float) Math.clamp(radius, 2, h * .3);
        int len = gun.weaponClass() == Gun.WeaponClass.SHOTGUN ? 4 : 6;
        for (int pass = 0; pass < 2; pass++) {
            float o = pass == 0 ? 1 : 0;
            int e = pass == 0 ? 2 : 0;
            int c = pass == 0 ? sh : col;
            bar(g, w, h, -gap - len - o, -.5F - o, len + e, 1 + e, c);
            bar(g, w, h, gap - o, -.5F - o, len + e, 1 + e, c);
            bar(g, w, h, -.5F - o, -gap - len - o, 1 + e, len + e, c);
            bar(g, w, h, -.5F - o, gap - o, 1 + e, len + e, c);
        }
        bar(g, w, h, -.5F, -.5F, 1, 1, col);
    }

    private static void renderHitmarker(GuiGraphicsExtractor g, int w, int h, float pt) {
        boolean kill = hitTier == CombatEventPayload.HIT_KILL;
        int rgb = switch (hitTier) {
            case CombatEventPayload.HIT_HEADSHOT -> 0xFFB82E;
            case CombatEventPayload.HIT_KILL -> 0xFF2B2B;
            default -> 0xFFFFFF;
        };
        float total = kill ? 16 : 11;
        float life = Math.clamp((hitTicks - pt) / total, 0F, 1F);
        // İsabet anında dışa açılır, sonra toplanıp söner.
        float open = 4 + (kill ? 5 : 3) * life * life;
        int color = (int) (255 * Math.min(1, life * 2.2F)) << 24 | rgb;
        int length = kill ? 8 : 6;
        for (int i = 0; i < length; i++) {
            float d = open + i;
            int t = kill ? 2 : 1;
            bar(g, w, h, -d - .5F, -d - .5F, t, t, color);
            bar(g, w, h, d - .5F, -d - .5F, t, t, color);
            bar(g, w, h, -d - .5F, d - .5F, t, t, color);
            bar(g, w, h, d - .5F, d - .5F, t, t, color);
        }
    }

    private static void renderDamageArcs(GuiGraphicsExtractor g, LocalPlayer player, int mx, int my) {
        for (DamageArc arc : DAMAGE_ARCS) {
            double dx = arc.attackerX() - player.getX();
            double dz = arc.attackerZ() - player.getZ();
            double worldYaw = Math.toDegrees(Math.atan2(-dx, dz));
            double relDeg = Mth.wrapDegrees(worldYaw - player.getYRot());
            double rad = Math.toRadians(relDeg);
            float alphaF = (float) arc.ticksLeft() / Math.max(1, arc.maxTicks());
            int a = Math.clamp((int) (alphaF * 220), 0, 220);
            int col = (a << 24) | 0xFF2828;
            int radius = 44;
            for (int step = -3; step <= 3; step++) {
                double sr = rad + Math.toRadians(step * 4.5);
                int px = mx + (int) (Math.sin(sr) * radius);
                int py = my - (int) (Math.cos(sr) * radius);
                g.fill(px - 2, py - 2, px + 3, py + 3, col);
            }
        }
    }

    private static float shownReload(Gun held, GunState st) {
        return held.shellByShell() ? (float) st.loaded() / Math.max(1, st.effectiveClip(held)) : GunAnimator.reloadProgress();
    }

    private static void renderAmmo(GuiGraphicsExtractor g, Font font, int w, int h, LocalPlayer player, ItemStack stack, Gun held, GunState st, float time) {
        GunPanel.gun(g, font, w, h, new GunPanel.Ammo(stack.getHoverName().getString(), GunUi.tr("barrelworks.firemode." + st.fireMode().key()), held, st,
                player.getAbilities().instabuild ? -1 : reserve(player, held), isReloading() ? shownReload(held, st) : -1F, gained, time - gainedAt,
                BarrelworksClient.RELOAD.getTranslatedKeyMessage().getString()), time);
        float age = time - drawnAt;
        if (age < HINT_TICKS) {
            String parts = BarrelworksClient.REFIT.getTranslatedKeyMessage().getString();
            String mode = BarrelworksClient.FIRE_MODE.getTranslatedKeyMessage().getString();
            GunPanel.hints(g, font, w, h, held.ammo().varied()
                    ? GunUi.tr("barrelworks.hud.keys_round", BarrelworksClient.ROUND.getTranslatedKeyMessage().getString(), parts, mode)
                    : GunUi.tr("barrelworks.hud.keys", parts, mode), Math.min(1, (HINT_TICKS - age) / 15F));
        }
    }

    private static int reserve(LocalPlayer player, Gun gun) {
        GunState state = GunItem.state(player.getMainHandItem());
        int[] counts = Supply.counts(player.getInventory(), gun.ammo());
        // Doldurunca hangi çeşit takılacaksa onun sayısı.
        Round round = state == null ? Round.BALL : AmmoRules.choose(gun, state, false, counts);
        return round == null ? 0 : counts[round.ordinal()];
    }

    /** Panellerin akıcı kısmı: yeni gelen mermi ve tuş ipucunun süresi. */
    private static void tickPanels(LocalPlayer player) {
        clock++;
        if (player == null) {
            shownGun = null;
            return;
        }
        Gun gun = GunItem.of(player.getMainHandItem());
        int count = gun == null ? 0 : reserve(player, gun);
        if (gun != shownGun) {
            if (gun != null && hinted.add(gun)) {
                drawnAt = clock;
            } else {
                drawnAt = -1000;
            }
            gained = 0;
        } else if (gun != null && count > lastReserve) {
            gained = (clock - gainedAt < 20 ? gained : 0) + count - lastReserve;
            gainedAt = clock;
        }
        shownGun = gun;
        lastReserve = count;
    }

    /** Yuvarlak dürbün: kenarı yumuşak gölgeli, artısı tam merkezde. Dokuyu tools/silah/efekt.py üretir. */
    private static void renderScope(GuiGraphicsExtractor g, int w, int h, GunState st, float ads) {
        int size = Math.min(w, h);
        float x = (w - size) / 2F;
        float y = (h - size) / 2F;
        int edgeX = (int) Math.ceil(x) + 1;
        int edgeY = (int) Math.ceil(y) + 1;
        g.fill(0, 0, edgeX, h, 0xFF000000);
        g.fill(w - edgeX, 0, w, h, 0xFF000000);
        if (y > 0) {
            g.fill(0, 0, w, edgeY, 0xFF000000);
            g.fill(0, h - edgeY, w, h, 0xFF000000);
        }
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.blit(RenderPipelines.GUI_TEXTURED, switch (st.optic()) {
            case SCOPE_8X -> SCOPE_8X;
            case NIGHT_SCOPE -> SCOPE_NIGHT;
            case THERMAL_SCOPE -> SCOPE_THERMAL;
            default -> SCOPE_4X;
        }, 0, 0, 0F, 0F, size, size, size, size);
        g.pose().popMatrix();
        // Göz dürbüne yaklaşırken karanlıktan açılır
        int dark = Math.clamp((int) ((1 - (ads - .85F) / .15F) * 255), 0, 255);
        if (dark > 4) {
            g.fill(0, 0, w, h, dark << 24);
        }
    }
}
