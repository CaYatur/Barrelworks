package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.compat.client.Gui;
import com.cayadev.barrelworks.item.BinocularsItem;
import com.cayadev.barrelworks.item.Gear;
import com.cayadev.barrelworks.item.GearItem;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.Worn;
import com.cayadev.barrelworks.net.ActionPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.joml.Matrix4f;

/** Dürbünün görüntüsü ve uzaklık ölçeri, gözlük göstergesi, paraşütün kubbesi ve uçuşu. */
public final class GearView {
    private static final Identifier LENSES = Barrelworks.id("textures/fx/binoculars.png");
    private static final Identifier CANOPY = Barrelworks.id("textures/block/gun/kubbe.png");
    private static final float UNIT = 0.025F;
    /** Dürbünün büyütmesi. */
    private static final double POWER = 7;
    private static boolean jumping;
    /** Dürbünün göze yaklaşması, 0..1. */
    private static double near;
    /** Son ölçülen uzaklık; ölçülemediyse -1. */
    private static double range = -1;

    private GearView() {
    }

    private static boolean looking(LocalPlayer player) {
        return player != null && player.isUsingItem() && player.getUseItem().getItem() instanceof BinocularsItem && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    /** Dürbünün yazdığı uzaklık, blok; ölçülemediyse -1. Denemeler de buradan okur. */
    public static double range() {
        return range;
    }

    static boolean goggles(LocalPlayer player) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        return head.is(ModItems.NIGHT_GOGGLES.get()) && Worn.on(head) && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    /** Gaz maskesi takılıyken yakındaki sis seyrelir. */
    static boolean masked() {
        LocalPlayer player = Minecraft.getInstance().player;
        return Worn.has(player, EquipmentSlot.HEAD, ModItems.GAS_MASK.get()) && BarrelworksConfig.allowed("gas_mask");
    }

    static void act(int action) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.connection.hasChannel(ActionPayload.TYPE)) {
            ClientPacketDistributor.sendToServer(new ActionPayload(action));
        }
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || Minecraft.getInstance().isPaused()) {
            near = 0;
            return;
        }
        boolean look = looking(player);
        near = Math.clamp(near + (look ? 0.34 : -0.5), 0, 1);
        range = look ? measure(player) : -1;

        boolean jump = player.input.keyPresses.jump();
        if (Gear.gliding(player) && !player.onGround()) {
            Vec3 way = new Vec3(0, 0, player.input.getMoveVector().y);
            Gear.glide(player, way.z, player.input.keyPresses.shift());
        } else if (jump && !jumping && !player.onGround() && player.getDeltaMovement().y < 0 && Worn.has(player, EquipmentSlot.CHEST, ModItems.PARACHUTE.get())) {
            act(ActionPayload.PARACHUTE);
        }
        jumping = jump;
    }

    /** Bakılan bloğa veya canlıya uzaklık. */
    private static double measure(LocalPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 far = eye.add(player.getLookAngle().scale(BinocularsItem.REACH));
        BlockHitResult wall = player.level().clip(new ClipContext(eye, far, ClipContext.Block.VISUAL, ClipContext.Fluid.ANY, player));
        double best = wall.getType() == HitResult.Type.MISS ? -1 : wall.getLocation().distanceTo(eye);
        Vec3 end = best < 0 ? far : wall.getLocation();
        EntityHitResult seen = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player, eye, end,
                new AABB(eye, end).inflate(1), entity -> !entity.isSpectator() && entity.isPickable(), eye.distanceToSqr(end));
        return seen == null ? best : seen.getLocation().distanceTo(eye);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (near > 0 && looking(Minecraft.getInstance().player)) {
            event.setFOV((float) (event.getFOV() * (1 - near * (1 - 1 / POWER))));
        }
    }

    /** Yakınlaştıkça fare de yavaşlar, bkz. {@link GunAnimator#onMouseSpeed}. */
    @SubscribeEvent
    public static void onMouseSpeed(CalculatePlayerTurnEvent event) {
        if (looking(Minecraft.getInstance().player)) {
            event.setMouseSensitivity(((event.getMouseSensitivity() * 0.6 + 0.2) * Math.cbrt(1 / POWER) - 0.2) / 0.6);
        }
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        if (looking(Minecraft.getInstance().player)) {
            event.setCanceled(true);
        }
    }

    static boolean hidesCrosshair() {
        return looking(Minecraft.getInstance().player);
    }

    // --- Ekran

    static void render(GuiGraphicsExtractor g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        int w = g.guiWidth();
        int h = g.guiHeight();
        if (looking(player) && near > 0.6) {
            lenses(g, mc.font, w, h, player);
        } else if (goggles(player)) {
            String left = GunUi.tr("barrelworks.scope.charge", GearItem.charge(player.getItemBySlot(EquipmentSlot.HEAD)));
            g.text(mc.font, left, w - 8 - mc.font.width(left), 8, 0xC0B8FFC8, false);
        }
    }

    private static void lenses(GuiGraphicsExtractor g, Font font, int w, int h, LocalPlayer player) {
        int wide = h * 3 / 2;
        int x = (w - wide) / 2;
        if (x > 0) {
            g.fill(0, 0, x + 1, h, 0xFF000000);
            g.fill(w - x - 1, 0, w, h, 0xFF000000);
        }
        Gui.texture(g, LENSES, x, 0, wide, h);
        String far = range < 0 ? GunUi.tr("barrelworks.binoculars.none") : GunUi.tr("barrelworks.binoculars.range", Math.round(range));
        g.text(font, far, w / 2 + 14, h / 2 + 12, 0xFFFF5A48, false);
        int bearing = Math.floorMod(Math.round(player.getYRot()) + 180, 360);
        String way = GunUi.tr("barrelworks.binoculars.bearing", bearing, GunUi.tr("barrelworks.compass." + Math.floorMod((bearing + 22) / 45, 8)));
        g.text(font, way, (w - font.width(way)) / 2, h / 8, 0xE0FFFFFF, false);
    }

    // --- Kubbe

    @SubscribeEvent
    public static void onSubmit(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 eye = event.getLevelRenderState().cameraRenderState.pos;
        for (Player player : mc.level.players()) {
            if (!Gear.gliding(player) || player.onGround() || player.isInvisible()) {
                continue;
            }
            Vec3 at = player.getPosition(partial).subtract(eye);
            BlockPos above = BlockPos.containing(player.getX(), player.getY() + 3, player.getZ());
            int light = mc.level.getBrightness(LightLayer.SKY, above) << 20 | mc.level.getBrightness(LightLayer.BLOCK, above) << 4;
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(at.x, at.y + 1.35, at.z);
            pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot)))
                    .rotate(Axis.XP.rotationDegrees((float) Math.sin((player.tickCount + partial) * 0.08) * 3)));
            event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutout(CANOPY), (p, vc) -> {
                Matrix4f m = p.pose();
                for (GunModels.Part part : GunModels.canopy().parts) {
                    float[] q = part.quads();
                    for (int i = 0; i < q.length; i += GunModels.STRIDE) {
                        for (int v = 0; v < 4; v++) {
                            vc.addVertex(m, q[i + v * 3] * UNIT, q[i + v * 3 + 1] * UNIT, q[i + v * 3 + 2] * UNIT).setColor(255, 255, 255, 255)
                                    .setUv(q[i + (v < 2 ? 15 : 17)], q[i + (v == 0 || v == 3 ? 18 : 16)]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                                    .setNormal(p, q[i + 12], q[i + 13], q[i + 14]);
                        }
                    }
                }
            });
            pose.popPose();
        }
    }
}
