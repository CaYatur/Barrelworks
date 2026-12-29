package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.BallisticSet;
import com.cayadev.barrelworks.core.BallisticSet.Piece;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Balistik setin bir parçası. Mermiye karşı koruması seviyesinden gelir, oyunun zırh puanından değil. */
public final class BallisticArmorItem extends Item {
    /** Örste de çelikle onarılır. */
    private static final TagKey<Item> REPAIRS = TagKey.create(Registries.ITEM, Barrelworks.id("repairs_ballistic"));
    private static final Map<Piece, ArmorType> TYPES = Map.of(
            Piece.HELMET, ArmorType.HELMET, Piece.CHESTPLATE, ArmorType.CHESTPLATE,
            Piece.LEGGINGS, ArmorType.LEGGINGS, Piece.BOOTS, ArmorType.BOOTS);

    private final BallisticSet set;

    private BallisticArmorItem(BallisticSet set, Properties properties) {
        super(properties);
        this.set = set;
    }

    public BallisticSet set() {
        return set;
    }

    static BallisticArmorItem create(BallisticSet set, Piece piece, Properties properties) {
        ArmorType type = TYPES.get(piece);
        ArmorMaterial material = material(set);
        Properties worn = properties.humanoidArmor(material, type);
        if (set.slowdown() > 0) {
            worn = worn.attributes(material.createAttributes(type).withModifierAdded(Attributes.MOVEMENT_SPEED,
                    new AttributeModifier(Barrelworks.id("ballistic_" + piece.key()), -set.slowdown() / 4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                    EquipmentSlotGroup.bySlot(type.getSlot())));
        }
        return new BallisticArmorItem(set, worn);
    }

    private static ArmorMaterial material(BallisticSet set) {
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        TYPES.forEach((piece, type) -> defense.put(type, set.armor(piece)));
        defense.put(ArmorType.BODY, 0);
        return new ArmorMaterial(set.durability(), defense, 12, SoundEvents.ARMOR_EQUIP_LEATHER, set.toughness(), 0F, REPAIRS,
                ResourceKey.create(EquipmentAssets.ROOT_ID, Barrelworks.id("ballistic_" + set.level())));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("tooltip.barrelworks.ballistic", Math.round(set.protection() * 100)).withStyle(ChatFormatting.AQUA));
    }
}
