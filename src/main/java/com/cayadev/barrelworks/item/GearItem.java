package com.cayadev.barrelworks.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Giyilen araç: gece görüş gözlüğü, gaz maskesi, paraşüt. Ne yaptıkları {@link Gear} içindedir. */
public final class GearItem extends Item {
    /** Gözlüğün bir kızıltaşla çalıştığı süre, saniye. */
    public static final int CHARGE = 120;

    private final EquipmentSlot slot;
    private final boolean powered;

    public GearItem(EquipmentSlot slot, String look, boolean powered, Properties properties) {
        super(properties.component(net.minecraft.core.component.DataComponents.EQUIPPABLE, Worn.on(slot, look, SoundEvents.ARMOR_EQUIP_LEATHER)));
        this.slot = slot;
        this.powered = powered;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return Worn.wear(player.getItemInHand(hand), player);
    }

    public static int charge(ItemStack stack) {
        return stack.getOrDefault(ModComponents.CHARGE.get(), 0);
    }

    static void charge(ItemStack stack, int seconds) {
        stack.set(ModComponents.CHARGE.get(), Math.max(0, seconds));
    }

    /** Çıkarılan gözlük kapanır, çıkarılan paraşüt toplanır. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot at) {
        if (at != slot && Worn.on(stack)) {
            Worn.turn(stack, false);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return powered ? charge(stack) > 0 : super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return powered ? Math.round(13F * Math.min(CHARGE, charge(stack)) / CHARGE) : super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return powered ? 0xFFE04030 : super.getBarColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        if (powered) {
            lines.accept(Component.translatable("tooltip.barrelworks.charge", charge(stack)).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
