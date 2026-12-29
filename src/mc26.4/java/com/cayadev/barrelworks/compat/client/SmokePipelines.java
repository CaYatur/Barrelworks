package com.cayadev.barrelworks.compat.client;

import com.cayadev.barrelworks.Barrelworks;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.jspecify.annotations.Nullable;

/** Sisin çizim hattı: derinliğe yazmaz ve ince kenarı kesmez, böylece yumaklar tek bir bulut gibi kaynaşır. */
public final class SmokePipelines {
    public static final Identifier TEXTURE = Barrelworks.id("textures/fx/sis.png");
    private static final Identifier SHADER = Barrelworks.id("core/sis");

    /** @param stage "gelişmiş saydamlık" ayarı açıkken çizimin aşaması, kapalıyken null */
    private record Key(boolean depth, @Nullable OitStage stage) {
    }

    public static final RenderType CLOUD_TYPE = RenderType.create("barrelworks_sis", RenderSetup.builder(stage -> pipeline(false, stage))
            .withTexture("Sampler0", TEXTURE)
            .useLightmap()
            .createRenderSetup());
    public static final RenderType DEPTH_TYPE = RenderType.create("barrelworks_sis_derinlik", RenderSetup.nonOitBuilder(pipeline(true, null))
            .withTexture("Sampler0", TEXTURE)
            .useLightmap()
            .createRenderSetup());

    private SmokePipelines() {
    }

    private static RenderPipeline pipeline(boolean depth, @Nullable OitStage stage) {
        return RenderPipelines.dynamicPipeline(new Key(depth, stage), SHADER, key -> {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                    .withVertexShader(SHADER)
                    .withFragmentShader(SHADER)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                    .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withCull(false);
            if (key.depth) {
                builder.withShaderDefine("SIS_DEPTH");
            }
            return RenderPipelines.finishDynamicPipeline(builder, Barrelworks.id(key.depth ? "sis_derinlik" : "sis"), !key.depth, key.stage,
                    plain -> plain.withColorTargetState(new ColorTargetState(key.depth ? new BlendFunction(BlendFactor.ZERO, BlendFactor.ONE) : BlendFunction.TRANSLUCENT))
                            .withDepthStencilState(key.depth ? DepthStencilState.DEFAULT : new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)),
                    null, null,
                    color -> color.withBindGroupLayout(BindGroupLayouts.SAMPLER2), null);
        });
    }

    static void register(RegisterRenderPipelinesEvent event) {
        event.registerDynamicPipelines((registrar, context) -> registrar.registerOit(stage -> pipeline(false, stage)));
    }
}
