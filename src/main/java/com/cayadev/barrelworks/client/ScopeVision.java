package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.gun.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

/**
 * Gece ve termal dürbünün görüntüsü. Gece dürbünü yalnız bakan oyuncunun ekranını aydınlatır. Termal, dürbünün görebildiği
 * canlıları anahtar bir renkle çevreler; gölgeleyici bu rengi sıcak, sahneyi soğuk çizer. Duvarın arkası görünmez.
 */
final class ScopeVision {
    private static final Identifier NIGHT = Barrelworks.id("night_scope");
    private static final Identifier GOGGLES = Barrelworks.id("night_goggles");
    private static final Identifier THERMAL = Barrelworks.id("thermal_scope");
    /** Gölgeleyicinin sıcak sayacağı renk. */
    private static final int HOT = 0xFFFF00FF;
    private static final double REACH = 160;
    /** Bizim verdiğimiz ekran aydınlatması; iksirin kendisine dokunulmaz. */
    private static MobEffectInstance light;

    private ScopeVision() {
    }

    /** Bakılan pilli dürbün, yoksa null. */
    private static Optic looking() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !Minecraft.getInstance().options.getCameraType().isFirstPerson() || !GunAnimator.scoped()) {
            return null;
        }
        GunState state = GunItem.state(player.getMainHandItem());
        return state != null && state.seesInDark() ? state.optic() : null;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            light = null;
            return;
        }
        boolean on = looking() == Optic.NIGHT_SCOPE || looking() == null && GearView.goggles(player);
        MobEffectInstance now = player.getEffect(MobEffects.NIGHT_VISION);
        if (on && now == null) {
            light = new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0, true, false, false);
            player.addEffect(light);
        } else if (!on && light != null) {
            if (now == light) {
                player.removeEffect(MobEffects.NIGHT_VISION);
            }
            light = null;
        }
    }

    @SubscribeEvent
    public static void onExtract(ExtractLevelRenderStateEvent event) {
        Optic optic = looking();
        if (optic == null) {
            if (Minecraft.getInstance().player != null && GearView.goggles(Minecraft.getInstance().player)) {
                Minecraft.getInstance().gameRenderer.getRequestedPostEffects().add(GOGGLES);
            }
            return;
        }
        Minecraft.getInstance().gameRenderer.getRequestedPostEffects().add(optic == Optic.NIGHT_SCOPE ? NIGHT : THERMAL);
        if (optic != Optic.THERMAL_SCOPE) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        Vec3 eye = player.getEyePosition();
        for (EntityRenderState state : event.getRenderState().entityRenderStates) {
            if (state instanceof LivingEntityRenderState && !state.isInvisible && state.distanceToCameraSq < REACH * REACH && seen(event.getLevel(), player, eye, state)) {
                state.outlineColor = HOT;
                state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
            }
        }
    }

    /** Gövdesi veya başı gerçekten görüş çizgisinde mi. */
    private static boolean seen(ClientLevel level, LocalPlayer player, Vec3 eye, EntityRenderState state) {
        for (double share : new double[] {0.9, 0.5}) {
            Vec3 at = new Vec3(state.x, state.y + state.boundingBoxHeight * share, state.z);
            if (level.clip(new ClipContext(eye, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }
}
