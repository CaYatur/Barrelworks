package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.world.TurretEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

/** Taret: ayak sabit durur, çatal sağa sola, baş ayrıca yukarı aşağı döner. */
final class TurretRenderer implements BlockEntityRenderer<TurretEntity, TurretRenderer.State> {
    private static final Identifier TEXTURE = Barrelworks.id("textures/block/gun/sentry_turret_esya.png");
    /** Model birimi: 40 birim bir blok. */
    private static final float UNIT = 0.025F;
    private static final float PIVOT = 27 * UNIT;

    static final class State extends BlockEntityRenderState {
        float yaw;
        float pitch;
    }

    TurretRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TurretEntity turret, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(turret, state, partialTick, camera, crumbling);
        state.yaw = turret.yaw(partialTick);
        state.pitch = turret.pitch(partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        draw(pose, collector, "base", state.lightCoords);
        // Namlu -z yönünde: sapması sıfırken güneye, +z yönüne bakar.
        pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(180 - state.yaw)));
        draw(pose, collector, "yaw", state.lightCoords);
        pose.translate(0, PIVOT, 0);
        pose.mulPose(new Matrix4f().rotate(Axis.XP.rotationDegrees(-state.pitch)));
        pose.translate(0, -PIVOT, 0);
        draw(pose, collector, "head", state.lightCoords);
        pose.popPose();
    }

    private static void draw(PoseStack pose, SubmitNodeCollector collector, String name, int light) {
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TEXTURE), (p, vc) -> {
            Matrix4f m = p.pose();
            for (GunModels.Part part : GunModels.turret().parts) {
                if (!part.name().equals(name)) {
                    continue;
                }
                float[] q = part.quads();
                int at = part.glow() ? LightCoordsUtil.FULL_BRIGHT : light;
                for (int i = 0; i < q.length; i += GunModels.STRIDE) {
                    for (int v = 0; v < 4; v++) {
                        vc.addVertex(m, q[i + v * 3] * UNIT, q[i + v * 3 + 1] * UNIT, q[i + v * 3 + 2] * UNIT).setColor(255, 255, 255, 255)
                                .setUv(q[i + (v < 2 ? 15 : 17)], q[i + (v == 0 || v == 3 ? 18 : 16)]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(at)
                                .setNormal(p, q[i + 12], q[i + 13], q[i + 14]);
                    }
                }
            }
        });
    }

    @Override
    public AABB getRenderBoundingBox(TurretEntity turret) {
        return new AABB(turret.getBlockPos()).inflate(0.4);
    }
}
