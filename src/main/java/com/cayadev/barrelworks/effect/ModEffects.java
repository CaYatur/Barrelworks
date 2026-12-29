package com.cayadev.barrelworks.effect;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Bleeding;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Modun etkileri. */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Barrelworks.ID);
    private static final ResourceKey<DamageType> HARM = ResourceKey.create(Registries.DAMAGE_TYPE, Barrelworks.id("bleeding"));
    /** İskelet, golem, balçık gibi kanı olmayanlar ve bosslar. */
    private static final TagKey<EntityType<?>> BLOODLESS = TagKey.create(Registries.ENTITY_TYPE, Barrelworks.id("does_not_bleed"));

    public static final DeferredHolder<MobEffect, MobEffect> BLEEDING = EFFECTS.register("bleeding", BleedingEffect::new);

    private ModEffects() {
    }

    private static final class BleedingEffect extends MobEffect {
        BleedingEffect() {
            super(MobEffectCategory.HARMFUL, 0x9C1418);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int ticksLeft, int amplifier) {
            return Bleeding.due(ticksLeft);
        }

        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity victim, int amplifier) {
            float harm = Bleeding.harm(victim.getHealth());
            if (harm > 0) {
                // Kanama, araya giren gerçek darbeye karşı koruma vermez.
                var cooldown = victim.damageCooldownTime;
                victim.damageCooldownTime = 0;
                victim.hurtServer(level, new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(HARM)), harm);
                victim.damageCooldownTime = cooldown;
            }
            return true;
        }
    }

    /** Merminin götürdüğü cana göre kanatır; yeni yara süreyi baştan başlatır. */
    public static void wound(LivingEntity victim, float lost) {
        if (BarrelworksConfig.BLEEDING.get() && Bleeding.starts(lost) && victim.isAlive() && !victim.getType().builtInRegistryHolder().is(BLOODLESS)) {
            victim.addEffect(new MobEffectInstance(BLEEDING, Bleeding.TICKS, 0, false, true, true));
        }
    }
}
