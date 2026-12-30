package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.compat.SyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Raftaki üç silah. */
public final class GunRackEntity extends SyncedBlockEntity {
    public static final int SIZE = 3;
    private final NonNullList<ItemStack> guns = NonNullList.withSize(SIZE, ItemStack.EMPTY);

    public GunRackEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GUN_RACK_ENTITY.get(), pos, state);
    }

    public ItemStack gun(int row) {
        return guns.get(row);
    }

    /** İstenen sıra doluysa ilk boş sıra; yer yoksa -1. */
    int freeFrom(int row) {
        if (guns.get(row).isEmpty()) {
            return row;
        }
        for (int i = 0; i < SIZE; i++) {
            if (guns.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    void put(int row, ItemStack gun) {
        guns.set(row, gun);
        broadcast();
    }

    ItemStack take(int row) {
        ItemStack gun = guns.set(row, ItemStack.EMPTY);
        if (!gun.isEmpty()) {
            broadcast();
        }
        return gun;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()) {
            Containers.dropContents(level, pos, guns);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        // Boş raf da yazılır; yoksa istemci alınan son silahı göstermeyi sürdürürdü.
        ContainerHelper.saveAllItems(output, guns, true);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        guns.clear();
        ContainerHelper.loadAllItems(input, guns);
    }

    @Override
    protected boolean sendsSaved() {
        return true;
    }

    @Override
    protected void share(CompoundTag tag) {
    }
}
