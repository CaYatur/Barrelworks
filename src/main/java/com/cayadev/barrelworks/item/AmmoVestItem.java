package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

/** Cephane yeleği: göğse giyilen iki sıralık mühimmat kutusu. Giyen silahını daha çabuk doldurur; koruması azdır. */
public final class AmmoVestItem extends AmmoBoxItem {
    private static final double QUICKER = 0.85;

    public AmmoVestItem(Properties properties) {
        super(2, properties.component(DataComponents.EQUIPPABLE, Worn.on(EquipmentSlot.CHEST, "ammo_vest", SoundEvents.ARMOR_EQUIP_LEATHER))
                .attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR,
                        new AttributeModifier(Barrelworks.id("ammo_vest"), 3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST).build()));
    }

    /** Yelek giyenin doldurma süresi. İstemci ile sunucu aynı sayıyı kullanır. */
    public static int quick(LivingEntity user, int ticks) {
        return user != null && BarrelworksConfig.allowed("ammo_vest") && user.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof AmmoVestItem ? Math.max(1, (int) Math.round(ticks * QUICKER)) : ticks;
    }

    /** Eğilerek sağ tık açar, düz sağ tık giyer. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return player.isSecondaryUseActive() ? super.use(level, player, hand) : Worn.wear(player.getItemInHand(hand), player);
    }

    /** Giyilen yeleği açar. */
    public static void openWorn(Player player) {
        ItemStack vest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (vest.getItem() instanceof AmmoVestItem && player.isAlive() && !player.isSpectator()) {
            open(player, () -> player.getItemBySlot(EquipmentSlot.CHEST));
        }
    }
}
