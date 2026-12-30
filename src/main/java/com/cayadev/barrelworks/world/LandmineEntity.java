package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.gun.Explosives;
import com.cayadev.barrelworks.gun.RangeTargetEntity;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import com.cayadev.barrelworks.item.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Mayın: konduktan üç saniye sonra kurulur, sonra üstüne basan ilk yabancıda patlar. */
public final class LandmineEntity extends Planted {
    public static final int ARMING = 60;
    private int age;

    public LandmineEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.LANDMINE_ENTITY.get(), pos, state);
    }

    static void tick(Level world, BlockPos pos, BlockState state, LandmineEntity mine) {
        ServerLevel level = (ServerLevel) world;
        if (mine.fuse >= 0) {
            if (--mine.fuse < 0) {
                mine.burst(level);
            }
            return;
        }
        if (mine.age < ARMING) {
            if (++mine.age == ARMING) {
                level.playSound(null, pos, ModSounds.MINE_ARM.get(), SoundSource.BLOCKS, 0.5F, 1);
            }
            return;
        }
        if (!BarrelworksConfig.allowed("landmine")) {
            return;
        }
        AABB pad = new AABB(pos.getX() + 0.2, pos.getY(), pos.getZ() + 0.2, pos.getX() + 0.8, pos.getY() + 0.25, pos.getZ() + 0.8);
        for (LivingEntity foot : level.getEntitiesOfClass(LivingEntity.class, pad)) {
            if (mine.sets(level, foot)) {
                level.playSound(null, pos, ModSounds.MINE_STEP.get(), SoundSource.BLOCKS, 1, 1);
                mine.fuse = 2;
                return;
            }
        }
    }

    /** Koyanda, takımında, yaratıcı moddaki oyuncuda ve hedef kuklasında patlamaz. */
    private boolean sets(ServerLevel level, LivingEntity foot) {
        if (!foot.isAlive() || foot.isSpectator() || foot instanceof TargetDummyEntity || foot instanceof RangeTargetEntity) {
            return false;
        }
        if (foot instanceof ServerPlayer player) {
            ServerPlayer own = ownerIn(level);
            return !player.isCreative() && !ownedBy(player) && (own == null || own.canHarmPlayer(player) && !own.isAlliedTo(player));
        }
        return true;
    }

    @Override
    protected void blast(ServerLevel level, Vec3 at, ServerPlayer by) {
        Explosives.mine(level, at.add(0, -0.3, 0), by);
    }
}
