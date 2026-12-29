package com.cayadev.barrelworks.compat.client;

import com.cayadev.barrelworks.Barrelworks;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** Sisin çizim hattı: derinliğe yazmaz ve ince kenarı kesmez, böylece yumaklar tek bir bulut gibi kaynaşır. */
public final class SmokePipelines {
    public static final Identifier TEXTURE = Barrelworks.id("textures/fx/sis.png");
    private static final Identifier SHADER = Barrelworks.id("core/sis");

    private static final RenderPipeline.Snippet BASE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withVertexShader(SHADER)
            .withFragmentShader(SHADER)
            .withCull(false)
            .buildSnippet();
    private static final RenderPipeline CLOUD = RenderPipeline.builder(BASE)
            .withLocation(Barrelworks.id("pipeline/sis"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();
    private static final RenderPipeline DEPTH = RenderPipeline.builder(BASE)
            .withLocation(Barrelworks.id("pipeline/sis_derinlik"))
            .withShaderDefine("SIS_DEPTH")
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ZERO, BlendFactor.ONE)))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();
    /** "Gelişmiş saydamlık" ayarı açıkken. */
    private static final OitPipelineSet CLOUD_OIT = OitPipelineSet.builder(Barrelworks.id("sis"), RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET)
                    .withVertexShader(SHADER)
                    .withFragmentShader(SHADER)
                    .withCull(false))
            .withAccumulateModifier(accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2))
            .build();

    public static final RenderType CLOUD_TYPE = RenderType.create("barrelworks_sis", RenderSetup.builder(CLOUD)
            .setOitPipelines(CLOUD_OIT)
            .withTexture("Sampler0", TEXTURE)
            .useLightmap()
            .createRenderSetup());
    public static final RenderType DEPTH_TYPE = RenderType.create("barrelworks_sis_derinlik", RenderSetup.builder(DEPTH)
            .withTexture("Sampler0", TEXTURE)
            .useLightmap()
            .createRenderSetup());

    private SmokePipelines() {
    }

    static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(CLOUD);
        event.registerPipeline(DEPTH);
        event.registerOitPipelineSet(CLOUD_OIT);
    }
}
