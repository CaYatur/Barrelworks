package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.joml.Matrix4f;

/**
 * Hedef kuklası. Model eşyayla aynıdır; kırmızı kafa, kum rengi gövde ve mavi bacaklar gerçek isabet bölgelerinin
 * başladığı yükseklikte ayrılır, sınırları ve hedef ortaları karanlıkta da parlar. Vurulunca geriye yatıp sallanır,
 * vurulan bölge kızarır.
 */
final class TargetDummyRenderer extends EntityRenderer<TargetDummyEntity, TargetDummyRenderer.State> {
    private static final Identifier TEXTURE = Barrelworks.id("textures/block/gun/target_dummy_esya.png");
    /** Model birimi 2,5 cm: 72 birim 1,8 blok. */
    private static final float UNIT = 0.025F;
    /** Giysi modeli iki blok boyundadır, kukla 1,8. */
    private static final float ARMOR = 0.9F;

    static final class State extends EntityRenderState {
        float yaw;
        float leanX;
        float leanZ;
        HitZone zone;
        boolean red;
        /** Üstündeki zırh, oyunun kendi giysi modeliyle çizilir. */
        final HumanoidRenderState worn = new HumanoidRenderState();
    }

    private final ArmorModelSet<HumanoidModel<HumanoidRenderState>> armor;
    private final EquipmentLayerRenderer equipment;

    TargetDummyRenderer(EntityRendererProvider.Context context) {
        super(context);
        armor = ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new);
        equipment = context.getEquipmentRenderer();
        shadowRadius = 0.45F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TargetDummyEntity dummy, State state, float partialTick) {
        super.extractRenderState(dummy, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, dummy.yRotO, dummy.getYRot());
        float since = dummy.sinceHit(partialTick);
        // Yay gibi: hızla geri yatar, birkaç kez sallanıp durur.
        float swing = since < 0 || since > 40 ? 0 : (float) (Math.exp(-since * 0.13) * Math.sin(since * 0.62) * dummy.hitPower());
        double push = Math.toRadians(dummy.hitYaw() - state.yaw);
        state.leanX = (float) (-swing * Math.cos(push));
        state.leanZ = (float) (-swing * Math.sin(push));
        state.zone = dummy.hitZone();
        state.worn.chestEquipment = dummy.getItemBySlot(EquipmentSlot.CHEST).copy();
        state.worn.legsEquipment = dummy.getItemBySlot(EquipmentSlot.LEGS).copy();
        state.worn.feetEquipment = dummy.getItemBySlot(EquipmentSlot.FEET).copy();
        state.worn.headEquipment = dummy.getItemBySlot(EquipmentSlot.HEAD).copy();
        state.red = since >= 0 && since < 5;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(180F - state.yaw)));
        // Gece uzaktan da seçilsin diye en az loş bir ışık alır.
        int light = state.lightCoords & 0xFFFF0000 | Math.max(state.lightCoords & 0xFFFF, 6 << 4);
        draw(state, pose, collector, light, true);
        pose.translate(0F, 0.055F, 0F);
        pose.mulPose(new Matrix4f().rotate(Axis.XP.rotationDegrees(state.leanX)).rotate(Axis.ZP.rotationDegrees(state.leanZ)));
        pose.translate(0F, -0.055F, 0F);
        draw(state, pose, collector, light, false);
        pose.scale(-ARMOR, -ARMOR, ARMOR);
        pose.translate(0F, -1.501F, 0F);
        piece(state.worn.chestEquipment, EquipmentSlot.CHEST, state, pose, collector, light);
        piece(state.worn.legsEquipment, EquipmentSlot.LEGS, state, pose, collector, light);
        piece(state.worn.feetEquipment, EquipmentSlot.FEET, state, pose, collector, light);
        piece(state.worn.headEquipment, EquipmentSlot.HEAD, state, pose, collector, light);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private void piece(ItemStack stack, EquipmentSlot slot, State state, PoseStack pose, SubmitNodeCollector collector, int light) {
        Equippable worn = stack.get(DataComponents.EQUIPPABLE);
        if (worn == null || worn.slot() != slot || worn.assetId().isEmpty()) {
            return;
        }
        equipment.renderLayers(slot == EquipmentSlot.LEGS ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS : EquipmentClientInfo.LayerType.HUMANOID,
                worn.assetId().get(), armor.get(slot), state.worn, stack, pose, collector, light, state.outlineColor);
    }

    private static void draw(State state, PoseStack pose, SubmitNodeCollector collector, int light, boolean base) {
        List<GunModels.Part> parts = GunModels.dummy().parts;
        String hit = !state.red || state.zone == null ? "" : switch (state.zone) {
            case HEAD -> "head";
            case BODY -> "body";
            case LIMB -> "limb";
        };
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TEXTURE), (p, vc) -> {
            Matrix4f m = p.pose();
            for (GunModels.Part part : parts) {
                if (part.name().equals("base") != base) {
                    continue;
                }
                float[] q = part.quads();
                int at = part.glow() ? LightCoordsUtil.FULL_BRIGHT : light;
                int overlay = part.name().equals(hit) ? OverlayTexture.pack(0, true) : OverlayTexture.NO_OVERLAY;
                for (int i = 0; i < q.length; i += GunModels.STRIDE) {
                    for (int v = 0; v < 4; v++) {
                        vc.addVertex(m, q[i + v * 3] * UNIT, q[i + v * 3 + 1] * UNIT, q[i + v * 3 + 2] * UNIT).setColor(255, 255, 255, 255)
                                .setUv(q[i + (v < 2 ? 15 : 17)], q[i + (v == 0 || v == 3 ? 18 : 16)]).setOverlay(overlay).setLight(at)
                                .setNormal(p, q[i + 12], q[i + 13], q[i + 14]);
                    }
                }
            }
        });
    }
}
