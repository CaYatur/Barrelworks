package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.item.ModItems;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * RK-7 roketi ve BL-40'ın bombası. Roket duman bırakarak düz uçar, bomba havada kavis çizer; ikisi de değdiği yerde patlar,
 * bkz. {@link Blast}.
 */
public final class RocketEntity extends Entity implements ItemSupplier {
    private UUID ownerId;
    private int life = 100;
    /** Atan blok kırabiliyordu; o çıksa da macera modundaki oyuncunun roketi blok kırmaz. */
    private boolean breaks = true;

    public RocketEntity(EntityType<? extends RocketEntity> type, Level level) {
        super(type, level);
    }

    /** Kavisli uçan 40 mm bomba mı, roket mi. */
    private boolean grenade() {
        return getType() == ModEntities.BL40_GRENADE.get();
    }

    private Ammo ammo() {
        return grenade() ? Ammo.GRENADE : Ammo.ROCKET;
    }

    public static RocketEntity spawn(ServerLevel level, ServerPlayer shooter, Gun gun) {
        boolean lobbed = gun == Gun.BL40;
        RocketEntity rocket = new RocketEntity(lobbed ? ModEntities.BL40_GRENADE.get() : ModEntities.RK7_ROCKET.get(), level);
        rocket.ownerId = shooter.getUUID();
        rocket.breaks = shooter.mayBuild();
        Vec3 eye = shooter.getEyePosition();
        Vec3 look = shooter.getLookAngle().normalize();
        rocket.setPos(eye.x + look.x * 1.1, eye.y - 0.08 + look.y * 1.1, eye.z + look.z * 1.1);
        rocket.setDeltaMovement(look.scale(lobbed ? 1.9 : 2.15));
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
        return new ItemStack(ModItems.ammo(ammo()));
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
        Vec3 vel = getDeltaMovement().add(0, grenade() ? -0.05 : -0.012, 0);
        Vec3 end = start.add(vel);

        if (level().isClientSide()) {
            if (grenade()) {
                level().addParticle(ParticleTypes.SMOKE, start.x, start.y, start.z, 0, 0.01, 0);
            } else {
                level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, start.x, start.y, start.z, 0, 0.02, 0);
                level().addParticle(ParticleTypes.FLAME, start.x, start.y, start.z, 0, 0, 0);
            }
            setPos(end);
            setDeltaMovement(vel);
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level();
        if (!grenade()) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, start.x, start.y, start.z, 2, 0.06, 0.06, 0.06, 0.01);
            serverLevel.sendParticles(ParticleTypes.FLAME, start.x, start.y, start.z, 2, 0.04, 0.04, 0.04, 0.01);
        }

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
        Ammo ammo = ammo();
        boolean allowed = grenade() ? BarrelworksConfig.GRENADES_BREAK_BLOCKS.get() : BarrelworksConfig.ROCKET_BREAKS_BLOCKS.get();
        Blast.at(level, at, this, shooter, grenade() ? Guns.GRENADE : Guns.ROCKET, distance -> DamageTable.blast(ammo, distance), DamageTable.reach(ammo), grenade() ? 2.6F : 4, allowed && breaks);
    }
}
