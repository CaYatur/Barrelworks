package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/** Giyilen eşyaların ortak işleri. */
public final class Worn {
    private Worn() {
    }

    /** @param look giyilince görünen doku takımının adı */
    static Equippable on(EquipmentSlot slot, String look, Holder<SoundEvent> sound) {
        return Equippable.builder(slot).setEquipSound(sound).setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Barrelworks.id(look))).setDamageOnHurt(false).build();
    }

    static InteractionResult wear(ItemStack stack, Player player) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable == null ? InteractionResult.PASS : equippable.swapWithEquipmentSlot(stack, player);
    }

    public static boolean has(LivingEntity entity, EquipmentSlot slot, net.minecraft.world.item.Item item) {
        return entity != null && entity.getItemBySlot(slot).is(item);
    }

    /** Açık mı: gözlüğün düğmesi, paraşütün kubbesi. */
    public static boolean on(ItemStack stack) {
        return stack.getOrDefault(ModComponents.ON.get(), false);
    }

    static void turn(ItemStack stack, boolean on) {
        if (on) {
            stack.set(ModComponents.ON.get(), true);
        } else {
            stack.remove(ModComponents.ON.get());
        }
    }
}
