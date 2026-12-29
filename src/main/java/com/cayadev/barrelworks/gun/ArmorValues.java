package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.BulletArmor;
import com.cayadev.barrelworks.item.BallisticArmorItem;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Giyilen zırhın mermiye karşı değeri ve mermiden yıpranması. Hesap {@link BulletArmor} içindedir. */
public final class ArmorValues {
    private static final Map<EquipmentSlot, BulletArmor.Slot> SLOTS = Map.of(
            EquipmentSlot.HEAD, BulletArmor.Slot.HELMET,
            EquipmentSlot.CHEST, BulletArmor.Slot.CHEST,
            EquipmentSlot.LEGS, BulletArmor.Slot.LEGS,
            EquipmentSlot.FEET, BulletArmor.Slot.BOOTS,
            EquipmentSlot.BODY, BulletArmor.Slot.ANIMAL);
    /** Her parçanın mermiden son yıprandığı an. */
    private static final Map<LivingEntity, Map<EquipmentSlot, Long>> WORN = new WeakHashMap<>();

    private ArmorValues() {
    }

    private static int level(LivingEntity wearer, ItemStack stack, ResourceKey<Enchantment> key) {
        return wearer.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }

    /** Tek parçanın koruması, büyüleriyle. */
    public static double piece(LivingEntity wearer, EquipmentSlot slot) {
        ItemStack stack = wearer.getItemBySlot(slot);
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.getItem() instanceof BallisticArmorItem ballistic) {
            return enchanted(wearer, stack, ballistic.set().protection());
        }
        double[] sum = new double[2];
        stack.forEachModifier(slot, (attribute, modifier) -> {
            if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                if (attribute.is(Attributes.ARMOR)) {
                    sum[0] += modifier.amount();
                } else if (attribute.is(Attributes.ARMOR_TOUGHNESS)) {
                    sum[1] += modifier.amount();
                }
            }
        });
        return enchanted(wearer, stack, BulletArmor.piece(SLOTS.get(slot), sum[0], sum[1]));
    }

    private static double enchanted(LivingEntity wearer, ItemStack stack, double plain) {
        return BulletArmor.enchanted(plain, level(wearer, stack, Enchantments.PROTECTION), level(wearer, stack, Enchantments.PROJECTILE_PROTECTION));
    }

    /** İsabet bölgesinin koruması, 0..0,8. At ve kurt zırhı bütün gövdeyi korur. */
    public static double protection(LivingEntity wearer, HitZone zone) {
        double animal = piece(wearer, EquipmentSlot.BODY);
        if (animal > 0) {
            return Math.min(BulletArmor.CAP, animal);
        }
        return BulletArmor.zone(zone, piece(wearer, EquipmentSlot.HEAD), piece(wearer, EquipmentSlot.CHEST),
                piece(wearer, EquipmentSlot.LEGS), piece(wearer, EquipmentSlot.FEET));
    }

    /** Vurulan bölgenin parçaları, on saniyede en çok bir kez, yüzde bir yıpranır. */
    static void wear(LivingEntity wearer, HitZone zone, long now) {
        List<EquipmentSlot> slots = switch (zone) {
            case HEAD -> List.of(EquipmentSlot.HEAD);
            case BODY -> List.of(EquipmentSlot.CHEST, EquipmentSlot.BODY);
            case LIMB -> List.of(EquipmentSlot.LEGS, EquipmentSlot.FEET);
        };
        for (EquipmentSlot slot : slots) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (!stack.isDamageableItem()) {
                continue;
            }
            Map<EquipmentSlot, Long> worn = WORN.computeIfAbsent(wearer, key -> new EnumMap<>(EquipmentSlot.class));
            if (BulletArmor.wearDue(now, worn.getOrDefault(slot, Long.MIN_VALUE))) {
                worn.put(slot, now);
                stack.hurtAndBreak(BulletArmor.wear(stack.getMaxDamage()), wearer, slot);
            }
        }
    }
}
