package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.net.CombatEventPayload;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** RK-7 roketi: duman bırakarak uçar, değdiği yerde patlar. Canlılara hasarı patlamanın değil {@link DamageTable#rocket} hesabınındır. */
public final class RocketEntity extends Entity implements ItemSupplier {
    private static final float BLAST = 4.0F;
    /** Patlama canlılara ayrıca vurmaz; blokları kırar, eşyaları ve araçları iter. */
    static final ExplosionDamageCalculator BLOCKS_ONLY = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return !(entity instanceof LivingEntity) && super.shouldDamageEntity(explosion, entity);
        }
    };

    private UUID ownerId;
    private int life = 100;
    /** Atan blok kırabiliyordu; o çıksa da macera modundaki oyuncunun roketi blok kırmaz. */
    private boolean breaks = true;

    public RocketEntity(EntityType<? extends RocketEntity> type, Level level) {
        super(type, level);
    }

    public static RocketEntity spawn(ServerLevel level, ServerPlayer shooter) {
        RocketEntity rocket = new RocketEntity(ModEntities.RK7_ROCKET.get(), level);
        rocket.ownerId = shooter.getUUID();
        rocket.breaks = shooter.mayBuild();
        Vec3 eye = shooter.getEyePosition();
        Vec3 look = shooter.getLookAngle().normalize();
        rocket.setPos(eye.x + look.x * 1.1, eye.y - 0.08 + look.y * 1.1, eye.z + look.z * 1.1);
        rocket.setDeltaMovement(look.scale(2.15));
        rocket.setYRot(shooter.getYRot());
        rocket.setXRot(shooter.getXRot());
        level.addFreshEntity(rocket);
        return rocket;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.ammo(Ammo.ROCKET));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.life = input.getIntOr("Life", 80);
        this.breaks = input.getBooleanOr("Breaks", true);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("Life", this.life);
        output.putBoolean("Breaks", breaks);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 start = position();
        Vec3 vel = getDeltaMovement().add(0, -0.012, 0);
        Vec3 end = start.add(vel);

        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, start.x, start.y, start.z, 0, 0.02, 0);
            level().addParticle(ParticleTypes.FLAME, start.x, start.y, start.z, 0, 0, 0);
            setPos(end);
            setDeltaMovement(vel);
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level();
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, start.x, start.y, start.z, 2, 0.06, 0.06, 0.06, 0.01);
        serverLevel.sendParticles(ParticleTypes.FLAME, start.x, start.y, start.z, 2, 0.04, 0.04, 0.04, 0.01);

        // Blok veya canlı çarpışma kontrolü
        HitResult blockHit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 hitPos = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : null;

        AABB sweep = getBoundingBox().expandTowards(vel).inflate(0.5);
        for (LivingEntity e : serverLevel.getEntitiesOfClass(LivingEntity.class, sweep)) {
            if (e.getUUID().equals(ownerId) && tickCount < 4 || e.isSpectator()) {
                continue;
            }
            Vec3 touched = e.getBoundingBox().inflate(0.3).clip(start, end).orElse(null);
            if (touched != null && (hitPos == null || start.distanceToSqr(touched) < start.distanceToSqr(hitPos))) {
                hitPos = touched;
            }
        }

        if (hitPos != null || --life <= 0) {
            // Patlama duvarın içinde değil önünde olur.
            explode(serverLevel, hitPos != null ? hitPos.subtract(vel.normalize().scale(0.15)) : end);
            discard();
            return;
        }
        setPos(end);
        setDeltaMovement(vel);
    }

    private void explode(ServerLevel level, Vec3 at) {
        ServerPlayer shooter = ownerId == null ? null : level.getServer().getPlayerList().getPlayer(ownerId);
        // Hasar bloklar kırılmadan hesaplanır: duvarın arkasındaki korunur.
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(DamageTable.ROCKET_REACH))) {
            double damage = DamageTable.rocket(Math.sqrt(target.getBoundingBox().distanceToSqr(at))) * ServerExplosion.getSeenPercent(at, target);
            if (damage > 0) {
                hurt(level, shooter, target, (float) Guns.scaled(target, damage), at);
            }
        }
        level.explode(this, Guns.rocket(level, this, shooter), BLOCKS_ONLY, at.x, at.y, at.z, BLAST, false,
                BarrelworksConfig.ROCKET_BREAKS_BLOCKS.get() && breaks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 5.0F, 0.72F);
        level.sendParticles(new DustParticleOptions(0xFF6A1A, 1.8F), at.x, at.y + 0.4, at.z, 30, 1.8, 1.2, 1.8, 0.08);
    }

    private void hurt(ServerLevel level, ServerPlayer shooter, LivingEntity target, float damage, Vec3 at) {
        if (target instanceof TargetDummyEntity dummy) {
            dummy.record(shooter, damage, 0, HitZone.BODY);
            return;
        }
        if (target instanceof ServerPlayer player && player != shooter && shooter != null && !shooter.canHarmPlayer(player)) {
            return;
        }
        if (!target.hurtServer(level, Guns.rocket(level, this, shooter), damage)) {
            return;
        }
        if (target instanceof ServerPlayer player && player != shooter) {
            Guns.hurtFrom(player, at, damage);
        }
        if (shooter != null && target != shooter) {
            Guns.hitmarker(shooter, target.isDeadOrDying() ? CombatEventPayload.HIT_KILL : CombatEventPayload.HIT_BODY);
        }
    }
}
