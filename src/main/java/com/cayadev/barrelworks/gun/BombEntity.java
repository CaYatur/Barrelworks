package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.effect.ModEffects;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.ModSounds;
import com.cayadev.barrelworks.net.CombatEventPayload;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Havadaki bomba: seker, süresi dolunca patlar. Molotof değdiği yerde kırılır ve orada bir süre yanar. */
public final class BombEntity extends Entity implements ItemSupplier {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(BombEntity.class, EntityDataSerializers.INT);
    /** Yanan alan sonra da aynı varlıktır; kaydedilir, dünya kapanıp açılınca sönmüş olmaz. */
    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(BombEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID ownerId;
    private int fuse = 50;
    private int bounces;
    private boolean breaks = true;
    /** Dönüşü yalnız görüntüdür. */
    public float spin;
    public float spinO;

    public BombEntity(EntityType<? extends BombEntity> type, Level level) {
        super(type, level);
    }

    public static BombEntity toss(ServerLevel level, ServerPlayer thrower, Bomb bomb) {
        BombEntity entity = new BombEntity(ModEntities.BOMB.get(), level);
        entity.entityData.set(KIND, bomb.ordinal());
        entity.ownerId = thrower.getUUID();
        entity.fuse = bomb.fuse();
        entity.breaks = thrower.mayBuild();
        Vec3 look = thrower.getLookAngle();
        Vec3 eye = thrower.getEyePosition();
        // Duvara yapışık atınca duvarın içinde doğmasın.
        HitResult wall = level.clip(new ClipContext(eye, eye.add(look.scale(0.6)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, thrower));
        Vec3 from = wall.getType() == HitResult.Type.MISS ? eye.add(look.scale(0.4)) : eye;
        entity.setPos(from.x, from.y - 0.12, from.z);
        double speed = thrower.isShiftKeyDown() ? 0.5 : bomb == Bomb.MOLOTOV ? 1.15 : 1.05;
        entity.setDeltaMovement(look.scale(speed).add(thrower.getDeltaMovement().scale(0.35)).add(0, 0.14, 0));
        level.addFreshEntity(entity);
        return entity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(BURNING, false);
    }

    public Bomb bomb() {
        return Bomb.values()[Math.clamp(entityData.get(KIND), 0, Bomb.values().length - 1)];
    }

    public boolean burning() {
        return entityData.get(BURNING);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.bomb(bomb()));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        entityData.set(KIND, Math.clamp(input.getIntOr("Kind", 0), 0, Bomb.values().length - 1));
        entityData.set(BURNING, input.getBooleanOr("Burning", false));
        fuse = input.getIntOr("Fuse", 40);
        breaks = input.getBooleanOr("Breaks", true);
        String owner = input.getStringOr("Owner", "");
        ownerId = owner.isEmpty() ? null : UUID.fromString(owner);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("Kind", bomb().ordinal());
        output.putBoolean("Burning", burning());
        output.putInt("Fuse", fuse);
        output.putBoolean("Breaks", breaks);
        if (ownerId != null) {
            output.putString("Owner", ownerId.toString());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (burning()) {
            burn();
            return;
        }
        if (level().isClientSide()) {
            // Yolu sunucu yürütür; burada yalnız takla atar.
            spinO = spin;
            spin += (float) Math.min(38, new Vec3(getX() - xo, getY() - yo, getZ() - zo).length() * 46);
            level().addParticle(bomb() == Bomb.MOLOTOV ? ParticleTypes.FLAME : ParticleTypes.SMOKE, getX(), getY() + 0.25, getZ(), 0, 0.01, 0);
            return;
        }
        Vec3 before = getDeltaMovement().add(0, -0.048, 0);
        setDeltaMovement(before);
        move(MoverType.SELF, before);
        boolean hit = horizontalCollision || verticalCollision;
        if (hit) {
            Vec3 after = getDeltaMovement();
            double x = horizontalCollision && Math.abs(after.x) < 1e-6 ? -before.x * 0.45 : after.x * 0.78;
            double y = verticalCollision ? -before.y * 0.42 : after.y;
            double z = horizontalCollision && Math.abs(after.z) < 1e-6 ? -before.z * 0.45 : after.z * 0.78;
            if (Math.abs(y) < 0.08) {
                y = 0;
                x *= 0.72;
                z *= 0.72;
            }
            setDeltaMovement(x, y, z);
        } else {
            setDeltaMovement(getDeltaMovement().scale(0.99));
        }
        ServerLevel level = (ServerLevel) level();
        if (bomb() == Bomb.MOLOTOV) {
            boolean touched = tickCount > 1 && !level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.15).expandTowards(getDeltaMovement()),
                    entity -> !entity.isSpectator() && (tickCount > 5 || !entity.getUUID().equals(ownerId))).isEmpty();
            if (hit || touched || isInWater() || --fuse <= 0) {
                shatter(level);
            }
            return;
        }
        if (hit && bounces < 4 && before.lengthSqr() > 0.02) {
            bounces++;
            level.playSound(null, getX(), getY(), getZ(), ModSounds.GRENADE_BOUNCE.get(), SoundSource.PLAYERS, 0.9F, 0.95F + random.nextFloat() * 0.15F);
        }
        if (--fuse <= 0) {
            Vec3 at = position().add(0, 0.25, 0);
            switch (bomb()) {
                case FRAG -> frag(level, at);
                case FLASH -> flash(level, at);
                case SMOKE -> {
                    level.playSound(null, at.x, at.y, at.z, ModSounds.SMOKE_HISS.get(), SoundSource.PLAYERS, 2.2F, 1);
                    Smoke.add(level, at);
                }
                default -> {
                }
            }
            discard();
        }
    }

    private ServerPlayer thrower(ServerLevel level) {
        return ownerId == null ? null : level.getServer().getPlayerList().getPlayer(ownerId);
    }

    /** Atan kendine zarar verir, takım arkadaşına oyunun ayarı izin veriyorsa verir. */
    private static boolean spared(ServerPlayer thrower, LivingEntity target) {
        return target.isSpectator() || target instanceof ServerPlayer player && player != thrower && thrower != null && !thrower.canHarmPlayer(player);
    }

    private void frag(ServerLevel level, Vec3 at) {
        ServerPlayer thrower = thrower(level);
        DamageSource source = Guns.source(level, Guns.GRENADE, this, thrower);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(Bomb.FRAG_REACH))) {
            double damage = Bomb.frag(Math.sqrt(target.getBoundingBox().distanceToSqr(at))) * ServerExplosion.getSeenPercent(at, target);
            if (damage <= 0 || spared(thrower, target)) {
                continue;
            }
            float amount = (float) Guns.scaled(target, damage);
            if (target instanceof TargetDummyEntity dummy) {
                dummy.record(thrower, amount, 0, HitZone.BODY);
                continue;
            }
            float before = target.getHealth();
            if (target.hurtServer(level, source, amount)) {
                ModEffects.wound(target, before - target.getHealth());
                Vec3 push = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(at).normalize().scale(0.045 * damage);
                target.push(push.x, Math.max(0.1, push.y), push.z);
                target.syncVelocity = true;
                if (target instanceof ServerPlayer player && player != thrower) {
                    Guns.hurtFrom(player, at, amount);
                }
                if (thrower != null && target != thrower) {
                    Guns.hitmarker(thrower, target.isDeadOrDying() ? CombatEventPayload.HIT_KILL : CombatEventPayload.HIT_BODY);
                }
            }
        }
        Blast.chain(level, at, 2.4F);
        if (BarrelworksConfig.GRENADES_BREAK_BLOCKS.get() && breaks) {
            level.explode(this, source, Blast.BLOCKS_ONLY, at.x, at.y, at.z, 2.4F, false, Level.ExplosionInteraction.TNT);
        }
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 4, 1.05F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.2, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.3, at.z, 30, 1.2, 0.7, 1.2, 0.05);
        level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.3, at.z, 40, 0.3, 0.3, 0.3, 1.1);
    }

    private void flash(ServerLevel level, Vec3 at) {
        level.playSound(null, at.x, at.y, at.z, ModSounds.FLASH_BANG.get(), SoundSource.PLAYERS, 3.5F, 1);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 2, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.3, at.z, 24, 0.6, 0.6, 0.6, 0.25);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(Bomb.FLASH_REACH))) {
            Vec3 eye = target.getEyePosition();
            boolean covered = level.clip(new ClipContext(eye, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, target)).getType() != HitResult.Type.MISS;
            if (target instanceof ServerPlayer player) {
                double power = player.isSpectator() ? 0 : Bomb.flash(eye.distanceTo(at), player.getLookAngle().dot(at.subtract(eye).normalize()), covered);
                if (power > 0.05) {
                    Guns.tell(player, CombatEventPayload.flash(power, Math.max(20, (int) (power * Bomb.FLASH_TICKS))));
                    if (power > 0.35) {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.FLASH_RING.get(), SoundSource.PLAYERS, (float) power * 0.9F, 1);
                    }
                }
            } else if (target instanceof Mob mob && !covered && eye.distanceTo(at) < Bomb.FLASH_MOBS) {
                stun(mob);
            }
        }
    }

    /** Canavar hedefini unutur, bir süre göremez ve ağır yürür. */
    private static void stun(Mob mob) {
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Bomb.FLASH_MOB_TICKS, 0, false, false, false));
        mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, Bomb.FLASH_MOB_TICKS, 4, false, false, false));
    }

    private void shatter(ServerLevel level) {
        level.playSound(null, getX(), getY(), getZ(), ModSounds.MOLOTOV_SHATTER.get(), SoundSource.PLAYERS, 2.4F, 1);
        if (isInWater()) {
            discard();
            return;
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.8F, 0.85F);
        // Duvara çarpınca alev dibe iner.
        HitResult ground = level.clip(new ClipContext(position().add(0, 0.2, 0), position().add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        setPos(ground.getLocation());
        setDeltaMovement(Vec3.ZERO);
        entityData.set(BURNING, true);
        fuse = Bomb.FIRE_TICKS;
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.3, getZ(), 60, 1.4, 0.3, 1.4, 0.1);
    }

    /** Yerdeki alev: içindekileri yakar, blokları tutuşturmaz. */
    private void burn() {
        if (level().isClientSide()) {
            for (int i = 0; i < 7; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double out = Math.sqrt(random.nextDouble()) * Bomb.FIRE_RADIUS;
                double x = getX() + Math.cos(angle) * out;
                double z = getZ() + Math.sin(angle) * out;
                level().addParticle(i == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, x, getY() + 0.1 + random.nextDouble() * 0.5, z, 0, 0.03 + random.nextDouble() * 0.05, 0);
            }
            return;
        }
        ServerLevel level = (ServerLevel) level();
        if (--fuse <= 0 || isInWater()) {
            discard();
            return;
        }
        if (fuse % 20 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.6F, 1);
        }
        if (fuse % 10 != 0) {
            return;
        }
        ServerPlayer thrower = thrower(level);
        Vec3 from = position().add(0, 0.4, 0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(Bomb.FIRE_RADIUS, 1.2, Bomb.FIRE_RADIUS))) {
            double x = target.getX() - getX();
            double z = target.getZ() - getZ();
            if (x * x + z * z > Bomb.FIRE_RADIUS * Bomb.FIRE_RADIUS || spared(thrower, target) || target.fireImmune()
                    || level.clip(new ClipContext(from, target.position().add(0, 0.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
                continue;
            }
            if (target instanceof TargetDummyEntity dummy) {
                dummy.record(thrower, (float) Guns.scaled(target, Bomb.FIRE_DAMAGE), 0, HitZone.LIMB);
                continue;
            }
            target.igniteForSeconds(3);
            target.hurtServer(level, Guns.source(level, Guns.MOLOTOV, this, thrower), (float) Guns.scaled(target, Bomb.FIRE_DAMAGE));
        }
    }
}
