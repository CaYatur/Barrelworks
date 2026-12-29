package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.compat.Noises;
import com.cayadev.barrelworks.effect.ModEffects;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** Sağ tıka bir buçuk saniye basınca kanamayı durdurur. Kanama yokken harcanmaz. */
public final class BandageItem extends Item {
    private static final int TICKS = 30;

    public BandageItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.hasEffect(ModEffects.BLEEDING)) {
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
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide() && user.removeEffect(ModEffects.BLEEDING)) {
            level.playSound(null, user.blockPosition(), Noises.woolPlace(), SoundSource.PLAYERS, 0.8F, 1.2F);
            stack.consume(1, user);
        }
        return stack;
    }
}
