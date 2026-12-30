package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.gun.GunItem;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Silah boyası. Öteki eldeki silaha sağ tıkla, çantadaki silaha kutuyla sağ tıklayarak sürülür. Bir kutu dört silah boyar. */
public final class PaintCanItem extends Item {
    public static final int COATS = 4;
    private final Paint paint;

    public PaintCanItem(Paint paint, Properties properties) {
        super(properties);
        this.paint = paint;
    }

    private boolean paints(ItemStack gun) {
        return GunItem.of(gun) != null && GunItem.paint(gun) != paint;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!paints(gun)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            GunItem.setPaint(gun, paint);
            level.playSound(null, player.blockPosition(), ModSounds.PAINT.get(), SoundSource.PLAYERS, 0.8F, 1);
            player.getItemInHand(hand).hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack can, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !paints(slot.getItem()) || !slot.allowModification(player)) {
            return false;
        }
        GunItem.setPaint(slot.getItem(), paint);
        slot.setChanged();
        player.playSound(ModSounds.PAINT.get(), 0.8F, 1);
        if (!player.getAbilities().instabuild) {
            can.setDamageValue(can.getDamageValue() + 1);
            if (can.getDamageValue() >= can.getMaxDamage()) {
                can.shrink(1);
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable(paint == Paint.NONE ? "tooltip.barrelworks.remover" : "tooltip.barrelworks.paint").withStyle(ChatFormatting.GRAY));
    }
}
