package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.bench.Workbench;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** Onarım seti: üç saniyede, tezgâh olmadan silahın veya balistik zırhın ömrünün üçte birini geri getirir. */
public final class RepairKitItem extends Item {
    private static final int TICKS = 60;

    public RepairKitItem(Properties properties) {
        super(properties);
    }

    /** Öteki eldeki yıpranmış eşya, o yoksa çantadakilerin ve giyilenlerin en yıpranmışı. */
    private static ItemStack worst(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (Workbench.repairSteel(player.getItemInHand(hand)) > 0) {
                return player.getItemInHand(hand);
            }
        }
        Inventory inventory = player.getInventory();
        ItemStack worst = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (Workbench.repairSteel(stack) > 0 && (worst.isEmpty() || Workbench.condition(stack) < Workbench.condition(worst))) {
                worst = stack;
            }
        }
        return worst;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (worst(player).isEmpty()) {
            return InteractionResult.PASS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (!level.isClientSide() && left % 15 == 0) {
            level.playSound(null, user.blockPosition(), ModSounds.ATTACH_SNAP.get(), SoundSource.PLAYERS, 0.5F, 0.8F + (left % 30) * 0.02F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide() && user instanceof Player player) {
            ItemStack worst = worst(player);
            if (!worst.isEmpty()) {
                Workbench.patch(worst);
                level.playSound(null, user.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.7F, 1.2F);
                stack.consume(1, user);
            }
        }
        return stack;
    }
}
