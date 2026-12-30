package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.Attachment.Underbarrel;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.core.DamageTable.Set;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** Silah sayılarının yazılı hâli. Eşya açıklaması ve eklenti ekranı aynı satırları kullanır. */
public final class GunText {
    private GunText() {
    }

    /** 14 -> "14", 1.15 -> "1,15" (Türkçede virgül). */
    public static String number(double value) {
        double round = value >= 20 ? Math.round(value) : value >= 3 ? Math.round(value * 10) / 10.0 : Math.round(value * 100) / 100.0;
        String text = round == Math.rint(round) ? String.valueOf((long) round) : String.valueOf(round);
        return text.replace('.', decimal());
    }

    private static char decimal() {
        return Component.translatable("barrelworks.decimal").getString().startsWith(",") ? ',' : '.';
    }

    /** "14 → 9"; iki mesafede aynıysa tek sayı. */
    public static String range(double near, double far) {
        return number(near).equals(number(far)) ? number(near) : number(near) + " → " + number(far);
    }

    public static Component zone(HitZone zone) {
        return Component.translatable("barrelworks.dmg.zone." + zone.name().toLowerCase(Locale.ROOT));
    }

    /** Eşyanın üstüne gelince çıkan kısa açıklama. */
    public static List<Component> tooltip(Gun gun, GunState state) {
        List<Component> lines = new ArrayList<>();
        String rounds = state.chambered() ? state.loaded() + "+1" : String.valueOf(state.loaded());
        lines.add(Component.translatable("barrelworks.dmg.tip.ammo", rounds, state.effectiveClip(gun),
                new ItemStack(ModItems.ammo(gun.ammo(), state.round())).getHoverName(),
                Component.translatable("barrelworks.firemode." + state.fireMode().key())).withStyle(ChatFormatting.GRAY));
        if (gun.isLauncher()) {
            lines.add(Component.translatable(gun.ammo() == com.cayadev.barrelworks.core.Ammo.GRENADE ? "barrelworks.dmg.grenade" : "barrelworks.dmg.rocket", number(DamageTable.blast(gun.ammo())), number(DamageTable.reach(gun.ammo()))).withStyle(ChatFormatting.GOLD));
        } else {
            lines.add(Component.translatable("barrelworks.dmg.tip.damage", damage(gun, HitZone.BODY), damage(gun, HitZone.HEAD), damage(gun, HitZone.LIMB)).withStyle(ChatFormatting.RED));
            lines.add(distance(gun).copy().withStyle(ChatFormatting.DARK_GRAY));
            lines.add(Component.translatable("barrelworks.dmg.tip.kills", kills(gun, HitZone.BODY, Set.NONE), kills(gun, HitZone.BODY, Set.NETHERITE)).withStyle(ChatFormatting.GOLD));
        }
        MutableComponent parts = parts(state);
        if (parts != null) {
            lines.add(Component.translatable("barrelworks.dmg.tip.parts", parts).withStyle(ChatFormatting.GREEN));
        }
        if (state.fired() > 0) {
            boolean jammed = state.jammed(gun);
            lines.add(Component.translatable(jammed ? "barrelworks.dmg.tip.jammed" : "barrelworks.dmg.tip.wear", Math.max(0, gun.life() - state.fired()), gun.life())
                    .withStyle(jammed ? ChatFormatting.RED : ChatFormatting.GRAY));
        }
        return lines;
    }

    /** Hasarın hangi mesafede azaldığı. */
    public static Component distance(Gun gun) {
        return gun.pellets() > 1 ? Component.translatable("barrelworks.dmg.distance_pellets", gun.nearBlocks(), gun.farBlocks(), gun.pellets())
                : Component.translatable("barrelworks.dmg.distance", gun.nearBlocks(), gun.farBlocks());
    }

    /** Bir atışın zırhsız hedefe hasarı, "yakın → uzak". */
    public static String damage(Gun gun, HitZone zone) {
        return range(DamageTable.shot(gun, gun.nearBlocks(), zone), DamageTable.shot(gun, gun.farBlocks(), zone));
    }

    /** Canı dolu oyuncuyu yakından deviren atış sayısı. */
    public static int kills(Gun gun, HitZone zone, Set set) {
        return DamageTable.shotsToKill(gun, 0, zone, set.protection());
    }

    private static MutableComponent parts(GunState state) {
        List<String> keys = new ArrayList<>();
        if (state.optic() != Optic.IRON) {
            keys.add("optic." + state.optic().key());
        }
        if (state.muzzle() != Muzzle.NONE) {
            keys.add("muzzle." + state.muzzle().key());
        }
        if (state.mag() != Mag.STANDARD) {
            keys.add("mag." + state.mag().key());
        }
        if (state.underbarrel() != Underbarrel.NONE) {
            keys.add("under." + state.underbarrel().key());
        }
        MutableComponent all = null;
        for (String key : keys) {
            Component name = Component.translatable("barrelworks.attach." + key);
            all = all == null ? name.copy() : all.append(", ").append(name);
        }
        return all;
    }

    /** Bir eklentinin takılınca neyi ne kadar değiştireceği; sayılar oyunun kullandığı hesaptan çıkar. */
    public static List<Component> change(Gun gun, GunState now, GunState next) {
        List<Component> lines = new ArrayList<>();
        percent(lines, "recoil_up", now.effectiveRecoilPitch(gun), next.effectiveRecoilPitch(gun), true);
        percent(lines, "recoil_side", now.effectiveRecoilYaw(gun), next.effectiveRecoilYaw(gun), true);
        percent(lines, "hip", now.effectiveHipSpread(gun), next.effectiveHipSpread(gun), true);
        percent(lines, "aim", now.effectiveAdsSpread(gun), next.effectiveAdsSpread(gun), true);
        value(lines, "clip", now.effectiveClip(gun), next.effectiveClip(gun), false);
        if (gun.shellByShell()) {
            value(lines, "shell", now.effectiveShellTicks(gun) / 20.0, next.effectiveShellTicks(gun) / 20.0, true);
        } else {
            value(lines, "reload", now.effectiveReloadTicks(gun, true) / 20.0, next.effectiveReloadTicks(gun, true) / 20.0, true);
        }
        value(lines, "ads", gun.adsTicks() / now.optic().adsSpeedMult() / 20.0, gun.adsTicks() / next.optic().adsSpeedMult() / 20.0, true);
        value(lines, "zoom", 1 / now.optic().fovFactor(), 1 / next.optic().fovFactor(), false);
        value(lines, "sound", now.heardFrom(), next.heardFrom(), true);
        if (next.hidesMuzzleFlash() && !now.hidesMuzzleFlash()) {
            lines.add(Component.translatable("barrelworks.dmg.change.flash_off").withStyle(ChatFormatting.GREEN));
        }
        if (next.hasLaser() && !now.hasLaser()) {
            lines.add(Component.translatable("barrelworks.dmg.change.laser").withStyle(ChatFormatting.GREEN));
        }
        if (lines.isEmpty()) {
            lines.add(Component.translatable("barrelworks.dmg.change.none").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    private static void percent(List<Component> lines, String key, double from, double to, boolean lowerIsBetter) {
        long change = Math.round((to / from - 1) * 100);
        if (change != 0) {
            lines.add(Component.translatable("barrelworks.dmg.change." + key, (change > 0 ? "+" : "-") + "%" + Math.abs(change))
                    .withStyle(change < 0 == lowerIsBetter ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
    }

    private static void value(List<Component> lines, String key, double from, double to, boolean lowerIsBetter) {
        if (!number(from).equals(number(to))) {
            lines.add(Component.translatable("barrelworks.dmg.change." + key, number(from), number(to))
                    .withStyle(to < from == lowerIsBetter ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
    }
}
