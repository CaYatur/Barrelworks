package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.gun.Explosives;
import com.cayadev.barrelworks.item.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Uzaktan patlayıcının sahibi ve fitili. Yüklü olan bütün patlayıcılar listededir; kumanda onları buradan bulur. */
public final class RemoteChargeEntity extends Planted {
    /** Kumandanın yettiği uzaklık, blok. */
    public static final int REACH = 64;
    private static final Set<RemoteChargeEntity> LOADED = ConcurrentHashMap.newKeySet();

    public RemoteChargeEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.REMOTE_CHARGE_ENTITY.get(), pos, state);
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        if (level instanceof ServerLevel) {
            LOADED.add(this);
        }
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level instanceof ServerLevel) {
            LOADED.add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED.remove(this);
    }

    /** Oyuncunun, kumandasının yettiği yerdeki patlayıcıları. */
    public static List<RemoteChargeEntity> near(ServerPlayer player) {
        List<RemoteChargeEntity> near = new ArrayList<>();
        for (RemoteChargeEntity charge : LOADED) {
            if (!charge.isRemoved() && charge.getLevel() == player.level() && charge.ownedBy(player)
                    && player.distanceToSqr(Vec3.atCenterOf(charge.getBlockPos())) <= REACH * REACH) {
                near.add(charge);
            }
        }
        return near;
    }

    /** Sunucu kapanınca liste boşalır. */
    public static void forget() {
        LOADED.clear();
    }

    /** Kumandanın sinyali: bip, sonra patlama. */
    public void signal(int delay) {
        if (fuse < 0) {
            fuse = delay;
        }
    }

    static void tick(Level world, BlockPos pos, BlockState state, RemoteChargeEntity charge) {
        if (charge.fuse < 0) {
            return;
        }
        ServerLevel level = (ServerLevel) world;
        if (charge.fuse % 4 == 0) {
            level.playSound(null, pos, ModSounds.CHARGE_BEEP.get(), SoundSource.BLOCKS, 1.4F, 1);
        }
        if (--charge.fuse < 0) {
            charge.burst(level);
        }
    }

    @Override
    protected void blast(ServerLevel level, Vec3 at, ServerPlayer by) {
        Explosives.charge(level, at, by);
    }
}
