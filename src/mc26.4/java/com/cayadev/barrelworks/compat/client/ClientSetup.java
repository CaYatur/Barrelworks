package com.cayadev.barrelworks.compat.client;

import com.cayadev.barrelworks.Barrelworks;
import java.util.function.BooleanSupplier;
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
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;

/** İstemci kayıtları. Sıra ve olay adları oyun sürümüne göre değişir, dışarıya aynı görünür. */
public final class ClientSetup {
    @FunctionalInterface
    public interface Hud {
        void draw(GuiGraphicsExtractor g, float partial);
    }

    private final IEventBus bus;
    private final DependentDeferredRegister.EntityRenderers entities = DependentDeferredRegister.createEntityRenderers(Barrelworks.ID);
    private final DependentDeferredRegister.BlockEntityRenderers blocks = DependentDeferredRegister.createBlockEntityRenderers(Barrelworks.ID);
    private final DependentDeferredRegister.ParticleProviders particles = DependentDeferredRegister.createParticleProviders(Barrelworks.ID);

    public ClientSetup(IEventBus bus) {
        this.bus = bus;
        entities.register(bus);
        blocks.register(bus);
        particles.register(bus);
        bus.addListener(SmokePipelines::register);
    }

    public <E extends Entity> void entity(DeferredHolder<EntityType<?>, ? extends EntityType<? extends E>> type, EntityRendererProvider<E> renderer) {
        entities.registerRenderer(type, renderer);
    }

    public <B extends BlockEntity, S extends BlockEntityRenderState> void block(DeferredHolder<BlockEntityType<?>, BlockEntityType<B>> type, BlockEntityRendererProvider<B, S> renderer) {
        blocks.registerRenderer(type, renderer);
    }

    public void particle(DeferredHolder<ParticleType<?>, SimpleParticleType> type, ParticleResources.SpriteParticleRegistration<SimpleParticleType> provider) {
        particles.registerSpriteRegistration(type, provider);
    }

    /** Ekranın en üstüne çizilen katman. */
    public void hud(Identifier id, Hud hud) {
        bus.addListener((RegisterHudLayersEvent event) -> event.registerAboveAll(id, g -> hud.draw(g, g.partialTicks())));
    }

    /** Koşul doğruyken oyunun nişangâhı çizilmez. */
    public void hideCrosshair(BooleanSupplier when) {
        NeoForge.EVENT_BUS.addListener((RenderHudLayerEvent.Pre event) -> {
            if (event.getName().equals(VanillaHudLayers.CROSSHAIR) && when.getAsBoolean()) {
                event.setCanceled(true);
            }
        });
    }
}
