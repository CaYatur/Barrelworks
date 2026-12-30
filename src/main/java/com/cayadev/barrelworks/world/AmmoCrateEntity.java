package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.item.AmmoBoxItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Cephane sandığının içi. */
public final class AmmoCrateEntity extends RandomizableContainerBlockEntity {
    private static final int ROWS = 3;
    private NonNullList<ItemStack> items = NonNullList.withSize(ROWS * 9, ItemStack.EMPTY);

    public AmmoCrateEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.AMMO_CRATE_ENTITY.get(), pos, state);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return AmmoBoxItem.holds(stack);
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return AmmoBoxItem.menu(MenuType.GENERIC_9x3, id, inventory, this, ROWS);
    }

    @Override
    public void startOpen(ContainerUser user) {
        if (level != null && !isRemoved() && !user.getLivingEntity().isSpectator()) {
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.5F, 1.1F);
        }
    }

    @Override
    public void stopOpen(ContainerUser user) {
        if (level != null && !isRemoved() && !user.getLivingEntity().isSpectator()) {
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 1.1F);
        }
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> next) {
        items = next;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.barrelworks.ammo_crate");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, items);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, items);
        }
    }
}
