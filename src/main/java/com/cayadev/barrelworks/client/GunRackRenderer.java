package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.world.GunRackBlock;
import com.cayadev.barrelworks.world.GunRackEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

/** Raftaki silahlar, namluları yana bakar. */
final class GunRackRenderer implements BlockEntityRenderer<GunRackEntity, GunRackRenderer.State> {
    static final class State extends BlockEntityRenderState {
        final ItemStackRenderState[] guns = new ItemStackRenderState[GunRackEntity.SIZE];
        final float[] length = new float[GunRackEntity.SIZE];
        float turn;
    }

    private final ItemModelResolver models;

    GunRackRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** Raftaki boyu, blok. */
    private static float length(Gun gun) {
        return switch (gun.weaponClass()) {
            case PISTOL -> 0.42F;
            case SMG -> 0.66F;
            default -> 0.94F;
        };
    }

    @Override
    public void extractRenderState(GunRackEntity rack, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(rack, state, partialTick, camera, crumbling);
        state.turn = 180 - rack.getBlockState().getValue(GunRackBlock.FACING).toYRot();
        for (int i = 0; i < GunRackEntity.SIZE; i++) {
            ItemStack stack = rack.gun(i);
            state.guns[i] = null;
            if (GunItem.of(stack) != null) {
                state.guns[i] = new ItemStackRenderState();
                state.length[i] = length(GunItem.of(stack));
                models.updateForTopItem(state.guns[i], stack, ItemDisplayContext.NONE, rack.getLevel(), null, i);
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.guns.length; i++) {
            ItemStackRenderState gun = state.guns[i];
            if (gun == null) {
                continue;
            }
            AABB box = gun.getModelBoundingBox();
            float scale = (float) (state.length[i] / Math.max(0.05, box.getZsize()));
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(state.turn)));
            // Kancanın üstü: sıranın yüksekliği, duvardan 5 nokta önde.
            pose.translate(0, (2.7 + i * 5) / 16, 5.3 / 16);
            pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(90)).scale(scale));
            pose.translate(-(box.minX + box.maxX) / 2, -box.minY - box.getYsize() * 0.45, -(box.minZ + box.maxZ) / 2);
            gun.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
