package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.gun.BombEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;

/** Havada takla atan bomba. Yanan molotofun kendisi çizilmez, alevi parçacıktır. */
final class BombRenderer extends EntityRenderer<BombEntity, BombRenderer.State> {
    static final class State extends EntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float yaw;
        float spin;
        boolean burning;
    }

    private final ItemModelResolver models;

    BombRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
        shadowRadius = 0.12F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BombEntity bomb, State state, float partialTick) {
        super.extractRenderState(bomb, state, partialTick);
        state.burning = bomb.burning();
        state.spin = Mth.lerp(partialTick, bomb.spinO, bomb.spin);
        state.yaw = (float) Math.toDegrees(Math.atan2(bomb.getDeltaMovement().x, bomb.getDeltaMovement().z)) + bomb.getId() * 47;
        models.updateForNonLiving(state.item, bomb.getItem(), ItemDisplayContext.GROUND, bomb);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.burning) {
            pose.pushPose();
            pose.translate(0, 0.125, 0);
            pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(state.yaw)).rotate(Axis.XP.rotationDegrees(state.spin)));
            pose.translate(0, -0.125, 0);
            state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }
}
