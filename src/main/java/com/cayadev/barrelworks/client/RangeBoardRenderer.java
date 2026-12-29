package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.core.RangeScore;
import com.cayadev.barrelworks.world.RangeBoardBlock;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

/** Poligon panosunun yazıları: başlık, süren atışın süresi ve puanı, ilk beş. */
final class RangeBoardRenderer implements BlockEntityRenderer<RangeBoardEntity, RangeBoardRenderer.State> {
    private static final float SCALE = 0.0082F;
    private static final int WIDTH = 104;

    static final class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        List<RangeScore.Entry> best = List.of();
        int left = -1;
        int points;
    }

    private final Font font;

    RangeBoardRenderer(BlockEntityRendererProvider.Context context) {
        font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RangeBoardEntity board, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(board, state, partialTick, camera, crumbling);
        state.facing = board.getBlockState().getValue(RangeBoardBlock.FACING);
        state.best = board.best();
        state.left = board.left();
        state.points = board.points();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0.9, 0.5);
        pose.mulPose(new Matrix4f().rotate(Axis.YP.rotationDegrees(-state.facing.toYRot())));
        pose.translate(0, 0, 0.0655);
        pose.scale(SCALE, -SCALE, SCALE);
        middle(collector, pose, Component.translatable("barrelworks.range.title"), 0, 0xFFFFB347);
        middle(collector, pose, state.left < 0 ? Component.translatable("barrelworks.range.start")
                : Component.translatable("barrelworks.range.running", state.left, state.points), 13, state.left < 0 ? 0xFFB8C0C8 : 0xFF7CFC8A);
        if (state.best.isEmpty()) {
            middle(collector, pose, Component.translatable("barrelworks.range.empty"), 42, 0xFF808890);
        }
        for (int i = 0; i < state.best.size(); i++) {
            RangeScore.Entry entry = state.best.get(i);
            String points = Integer.toString(entry.points());
            String name = font.plainSubstrByWidth(entry.name(), WIDTH - 20 - font.width(points));
            int color = i == 0 ? 0xFFFFE27A : 0xFFFFFFFF;
            text(collector, pose, Component.literal(i + 1 + ". " + name).getVisualOrderText(), -WIDTH / 2F, 29 + i * 11, color);
            text(collector, pose, Component.literal(points).getVisualOrderText(), WIDTH / 2F - font.width(points), 29 + i * 11, color);
        }
        pose.popPose();
    }

    private void middle(SubmitNodeCollector collector, PoseStack pose, Component line, float y, int color) {
        FormattedCharSequence text = line.getVisualOrderText();
        text(collector, pose, text, -font.width(text) / 2F, y, color);
    }

    private static void text(SubmitNodeCollector collector, PoseStack pose, FormattedCharSequence line, float x, float y, int color) {
        collector.submitText(pose, x, y, line, false, Font.DisplayMode.POLYGON_OFFSET, LightCoordsUtil.FULL_BRIGHT, color, 0, 0);
    }
}
