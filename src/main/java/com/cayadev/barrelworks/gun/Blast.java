package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.net.CombatEventPayload;
import com.cayadev.barrelworks.world.Planted;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Roket, 40 mm bomba, mayın ve uzaktan patlayıcının ortak patlaması. Canlılara hasarı oyunun patlaması değil, modun kendi sayıları verir. */
public final class Blast {
    /** Patlama canlılara ayrıca vurmaz; blokları kırar, eşyaları ve araçları iter. */
    static final ExplosionDamageCalculator BLOCKS_ONLY = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return !(entity instanceof LivingEntity) && super.shouldDamageEntity(explosion, entity);
        }
    };

    private Blast() {
    }

    /**
     * @param direct patlayan varlık; blokların patlamasında null
     * @param owner  atan veya koyan oyuncu, sunucuda değilse null
     * @param damage patladığı yerden uzaklığa göre can
     * @param reach  hasarın bittiği uzaklık, blok
     * @param size   oyunun patlamasının gücü: kırılan blokların ve görüntünün boyu
     */
    static void at(ServerLevel level, Vec3 at, Entity direct, ServerPlayer owner, ResourceKey<DamageType> type, DoubleUnaryOperator damage, double reach, float size, boolean breaks) {
        DamageSource source = Guns.source(level, type, direct, owner);
        // Hasar bloklar kırılmadan hesaplanır: duvarın arkasındaki korunur.
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(reach))) {
            double full = damage.applyAsDouble(Math.sqrt(target.getBoundingBox().distanceToSqr(at))) * ServerExplosion.getSeenPercent(at, target);
            if (full > 0) {
                hurt(level, source, owner, target, (float) Guns.scaled(target, full), at);
            }
        }
        level.explode(direct, source, BLOCKS_ONLY, at.x, at.y, at.z, size, false, breaks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        chain(level, at, size);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3 + size / 2, 1.12F - size * 0.1F);
        level.sendParticles(new DustParticleOptions(0xFF6A1A, 1.8F), at.x, at.y + 0.4, at.z, Math.round(size * 7.5F), size * 0.45, size * 0.3, size * 0.45, 0.08);
    }

    /** Yakındaki mayın ve patlayıcılar da gider. Blok kırmayan patlamayı oyun bloklara haber vermez, bu yüzden elle aranır. */
    static void chain(ServerLevel level, Vec3 at, float size) {
        double reach = size * 1.2;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(at.subtract(reach, reach, reach)), BlockPos.containing(at.add(reach, reach, reach)))) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof Planted planted && Vec3.atCenterOf(pos).distanceTo(at) <= reach && open(level, at, pos)) {
                planted.soon();
            }
        }
    }

    private static boolean open(ServerLevel level, Vec3 at, BlockPos pos) {
        BlockHitResult wall = level.clip(new ClipContext(at, Vec3.atCenterOf(pos), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return wall.getType() == HitResult.Type.MISS || wall.getBlockPos().equals(pos);
    }

    private static void hurt(ServerLevel level, DamageSource source, ServerPlayer owner, LivingEntity target, float damage, Vec3 at) {
        if (target instanceof TargetDummyEntity dummy) {
            dummy.record(owner, damage, 0, HitZone.BODY);
            return;
        }
        if (target instanceof ServerPlayer player && player != owner && owner != null && !owner.canHarmPlayer(player)) {
            return;
        }
        if (!target.hurtServer(level, source, damage)) {
            return;
        }
        if (target instanceof ServerPlayer player && player != owner) {
            Guns.hurtFrom(player, at, damage);
        }
        if (owner != null && target != owner) {
            Guns.hitmarker(owner, target.isDeadOrDying() ? CombatEventPayload.HIT_KILL : CombatEventPayload.HIT_BODY);
        }
    }
}
