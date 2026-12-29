package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Özel mod parçacıkları (kovan, namlu dumanı, çarpma tozu ve kıvılcımı). */
public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, Barrelworks.ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHELL_CASING = TYPES.register("shell_casing", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHELL_HULL = TYPES.register("shell_hull", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GUN_SMOKE = TYPES.register("gun_smoke", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> IMPACT_DUST = TYPES.register("impact_dust", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> IMPACT_SPARK = TYPES.register("impact_spark", () -> new SimpleParticleType(false));

    private ModParticles() {
    }
}
