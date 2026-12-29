package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.BallisticsMath;
import com.cayadev.barrelworks.core.Turret;
import com.cayadev.barrelworks.gun.OtherShots;
import com.cayadev.barrelworks.gun.Smoke;
import com.cayadev.barrelworks.item.ModItems;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/**
 * Taretin hedef seçmesi, dönmesi ve ateşi. Sunucu ile istemci aynı kuralla döner; ağdan yalnız hedefin kimliği ve kalan
 * mermi gider. Kızıltaş sinyali alırken susar.
 */
public final class TurretEntity extends BlockEntity {
    private int rounds;
    private UUID owner;
    /** Hedefin kimliği, yoksa -1. */
    private int target = -1;
    private double yaw;
    private double pitch;
    private double yawBefore;
    private double pitchBefore;
    private int burst;
    private int wait;
    private int clock;
    /** Son iletilenden beri mermi değişti. */
    private boolean stale;

    public TurretEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.TURRET_ENTITY.get(), pos, state);
        yaw = yawBefore = rest();
    }

    public int rounds() {
        return rounds;
    }

    public int target() {
        return target;
    }

    public float yaw(float partial) {
        return (float) (yawBefore + (yaw - yawBefore) * partial);
    }

    public float pitch(float partial) {
        return (float) (pitchBefore + (pitch - pitchBefore) * partial);
    }

    void own(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    /** @return alınan mermi */
    public int load(int offered) {
        int taken = Math.min(offered, Turret.CAPACITY - rounds);
        if (taken > 0) {
            rounds += taken;
            share();
        }
        return taken;
    }

    void unload(ServerPlayer player) {
        while (rounds > 0) {
            int part = Math.min(64, rounds);
            rounds -= part;
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.ammo(Turret.GUN.ammo()), part), Prediction.SERVER_ONLY);
        }
        share();
    }

    private double rest() {
        return getBlockState().getValue(TurretBlock.FACING).toYRot();
    }

    private Vec3 pivot() {
        return Vec3.atBottomCenterOf(worldPosition).add(0, Turret.PIVOT, 0);
    }

    private static Vec3 aim(LivingEntity target, float partial) {
        return target.getPosition(partial).add(0, target.getBbHeight() * 0.6, 0);
    }

    /** Hedefe, yoksa duruş yönünün iki yanına doğru döner. */
    private void turn(@Nullable LivingEntity at, boolean asleep) {
        yawBefore = yaw;
        pitchBefore = pitch;
        double wantYaw = rest() + (asleep ? 0 : Math.sin(clock * 0.025) * 50);
        double wantPitch = asleep ? 32 : 0;
        double step = 2;
        if (at != null) {
            Vec3 way = aim(at, 1).subtract(pivot());
            wantYaw = Math.toDegrees(Math.atan2(-way.x, way.z));
            wantPitch = -Math.toDegrees(Math.atan2(way.y + BallisticsMath.gravityDropAtDistance(Turret.GUN, way.length()), way.horizontalDistance()));
            step = Turret.TURN;
        }
        yaw = Turret.turn(yaw, wantYaw, step);
        pitch = Math.clamp(Turret.turn(pitch, wantPitch, step), -Turret.UP, Turret.DOWN);
    }

    static void animate(Level level, BlockPos pos, BlockState state, TurretEntity turret) {
        turret.clock++;
        turret.turn(level.getEntity(turret.target) instanceof LivingEntity at ? at : null, turret.rounds == 0 || level.hasNeighborSignal(pos));
    }

    static void tick(Level world, BlockPos pos, BlockState state, TurretEntity turret) {
        ServerLevel level = (ServerLevel) world;
        turret.clock++;
        boolean asleep = turret.rounds == 0 || level.hasNeighborSignal(pos);
        LivingEntity at = level.getEntity(turret.target) instanceof LivingEntity living ? living : null;
        if (asleep || at != null && !turret.wants(level, at)) {
            at = null;
        }
        if (!asleep && at == null && turret.clock % 5 == 0) {
            at = turret.pick(level);
            if (at != null) {
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.6F, 1.8F);
            }
        }
        int id = at == null ? -1 : at.getId();
        if (id != turret.target || turret.stale && turret.clock % 10 == 0) {
            turret.target = id;
            turret.share();
        }
        turret.turn(at, asleep);
        if (turret.wait > 0) {
            turret.wait--;
        } else if (at != null) {
            turret.shoot(level, at);
        }
    }

    private void shoot(ServerLevel level, LivingEntity at) {
        Vec3 pivot = pivot();
        Vec3 way = aim(at, 1).subtract(pivot);
        double off = Turret.off(yaw, Math.toDegrees(Math.atan2(-way.x, way.z)));
        double lift = Math.abs(pitch + Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
        if (off > Turret.READY || lift > Turret.READY) {
            return;
        }
        Vec3 look = Vec3.directionFromRotation((float) pitch, (float) yaw);
        Vec3 muzzle = pivot.add(look.scale(Turret.MUZZLE));
        OtherShots.fire(level, null, Turret.GUN, muzzle, look, muzzle, Turret.SPREAD, BarrelworksConfig.TURRET_DAMAGE.get(), true, entity -> entity instanceof LivingEntity living && !hostile(level, living));
        rounds--;
        stale = true;
        setChanged();
        burst++;
        wait = burst % Turret.BURST == 0 ? Turret.REST : Turret.GAP - 1;
    }

    private @Nullable LivingEntity pick(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(Turret.RANGE), living -> wants(level, living)).stream()
                .min(Comparator.comparingDouble(living -> living.distanceToSqr(pivot()))).orElse(null);
    }

    private boolean wants(ServerLevel level, LivingEntity living) {
        if (!living.isAlive() || living.isInvisible() || !hostile(level, living) || living.distanceToSqr(pivot()) > Turret.RANGE * Turret.RANGE) {
            return false;
        }
        Vec3 pivot = pivot();
        Vec3 at = aim(living, 1);
        Vec3 way = at.subtract(pivot);
        double angle = Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
        // Kendi gövdesine takılmasın diye bakış namlunun ucundan başlar.
        Vec3 from = pivot.add(way.normalize().scale(Turret.MUZZLE));
        return angle < Turret.UP && angle > -Turret.DOWN
                && level.clip(new ClipContext(from, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS
                && !Smoke.hides(level, from, at);
    }

    /** Canavarlar; ayarı açıksa sahibinden ve takımından olmayan oyuncular da. Kızmamış tarafsız canavara dokunmaz. */
    private boolean hostile(ServerLevel level, Entity entity) {
        if (entity instanceof ServerPlayer player) {
            ServerPlayer own = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
            return BarrelworksConfig.TURRET_PLAYERS.get() && !player.getUUID().equals(owner) && !player.isCreative() && !player.isSpectator()
                    && (own == null || !own.isAlliedTo(player));
        }
        if (!(entity instanceof Enemy)) {
            return false;
        }
        return !(entity instanceof NeutralMob) || entity instanceof Mob mob && mob.getTarget() != null;
    }

    private void share() {
        stale = false;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        while (level != null && !level.isClientSide() && rounds > 0) {
            int part = Math.min(64, rounds);
            rounds -= part;
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(ModItems.ammo(Turret.GUN.ammo()), part));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("rounds", rounds);
        if (owner != null) {
            output.putString("owner", owner.toString());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        rounds = Math.clamp(input.getIntOr("rounds", 0), 0, Turret.CAPACITY);
        String id = input.getStringOr("owner", "");
        owner = id.isEmpty() ? null : UUID.fromString(id);
        target = input.getIntOr("target", -1);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("rounds", rounds);
        tag.putInt("target", target);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
