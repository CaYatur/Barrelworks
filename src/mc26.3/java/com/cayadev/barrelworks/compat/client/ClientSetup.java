package com.cayadev.barrelworks.compat.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;

/** İstemci kayıtları. Sıra ve olay adları oyun sürümüne göre değişir, dışarıya aynı görünür. */
public final class ClientSetup {
    @FunctionalInterface
    public interface Hud {
        void draw(GuiGraphicsExtractor g, float partial);
    }

    private final IEventBus bus;
    private final List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers = new ArrayList<>();
    private final List<Consumer<RegisterParticleProvidersEvent>> particles = new ArrayList<>();

    public ClientSetup(IEventBus bus) {
        this.bus = bus;
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> renderers.forEach(each -> each.accept(event)));
        bus.addListener((RegisterParticleProvidersEvent event) -> particles.forEach(each -> each.accept(event)));
        bus.addListener(SmokePipelines::register);
    }

    public <E extends Entity> void entity(DeferredHolder<EntityType<?>, ? extends EntityType<? extends E>> type, EntityRendererProvider<E> renderer) {
        renderers.add(event -> event.registerEntityRenderer(type.get(), renderer));
    }

    public <B extends BlockEntity, S extends BlockEntityRenderState> void block(DeferredHolder<BlockEntityType<?>, BlockEntityType<B>> type, BlockEntityRendererProvider<B, S> renderer) {
        renderers.add(event -> event.registerBlockEntityRenderer(type.get(), renderer));
    }

    public void particle(DeferredHolder<ParticleType<?>, SimpleParticleType> type, ParticleResources.SpriteParticleRegistration<SimpleParticleType> provider) {
        particles.add(event -> event.registerSpriteSet(type.get(), provider));
    }

    /** Ekranın en üstüne çizilen katman. */
    public void hud(Identifier id, Hud hud) {
        bus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(id, (g, delta) -> hud.draw(g, delta.getGameTimeDeltaPartialTick(false))));
    }

    /** Koşul doğruyken oyunun nişangâhı çizilmez. */
    public void hideCrosshair(BooleanSupplier when) {
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre event) -> {
            if (event.getName().equals(VanillaGuiLayers.CROSSHAIR) && when.getAsBoolean()) {
                event.setCanceled(true);
            }
        });
    }
}
