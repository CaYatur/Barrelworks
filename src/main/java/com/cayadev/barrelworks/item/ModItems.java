package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Attachment;
import com.cayadev.barrelworks.core.BallisticSet;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.core.Round;
import com.cayadev.barrelworks.gun.BombItem;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.TargetDummyItem;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Silahlar, mermiler, parçalar, eklentiler ve hedef kuklası. */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Barrelworks.ID);
    private static final TagKey<Item> STEELS = TagKey.create(Registries.ITEM, Barrelworks.id("repairs_ballistic"));

    private static final Map<Gun, DeferredItem<GunItem>> GUNS = guns();
    /** Kimliğine göre bütün mermiler, çeşitleriyle. */
    private static final Map<String, DeferredItem<Item>> AMMO = ammo();

    /** Boş kovan: tezgâhta bakıra döner. */
    public static final DeferredItem<Item> CASING = ITEMS.registerItem("casing", Item::new);
    public static final DeferredItem<AmmoBoxItem> AMMO_BOX = ITEMS.registerItem("ammo_box", properties -> new AmmoBoxItem(1, properties.stacksTo(1)));

    public static final DeferredItem<Item> STEEL = ITEMS.registerItem("steel", Item::new);
    public static final DeferredItem<Item> GUN_BARREL = ITEMS.registerItem("gun_barrel", Item::new);
    public static final DeferredItem<Item> GUN_ACTION = ITEMS.registerItem("gun_action", Item::new);
    public static final DeferredItem<Item> BALLISTIC_FABRIC = ITEMS.registerItem("ballistic_fabric", Item::new);

    /** Kimliğine göre balistik setin bütün parçaları. */
    private static final Map<String, DeferredItem<BallisticArmorItem>> ARMOR = armor();
    public static final DeferredItem<BandageItem> BANDAGE = ITEMS.registerItem("bandage", properties -> new BandageItem(properties.stacksTo(16)));

    /** Eklenti anahtarına göre eklenti eşyaları. */
    private static final Map<String, DeferredItem<Item>> ATTACHMENTS = attachments();

    private static final Map<Bomb, DeferredItem<BombItem>> BOMBS = bombs();

    public static final DeferredItem<TargetDummyItem> TARGET_DUMMY = ITEMS.registerItem("target_dummy",
            properties -> new TargetDummyItem(properties.stacksTo(16)));

    public static final DeferredItem<KnifeItem> COMBAT_KNIFE = ITEMS.registerItem("combat_knife", KnifeItem::new);
    public static final DeferredItem<MedicineItem> MEDKIT = ITEMS.registerItem("medkit", properties -> new MedicineItem(MedicineItem.Kind.MEDKIT, properties.stacksTo(4)));
    public static final DeferredItem<MedicineItem> ADRENALINE = ITEMS.registerItem("adrenaline", properties -> new MedicineItem(MedicineItem.Kind.ADRENALINE, properties.stacksTo(8)));
    public static final DeferredItem<RepairKitItem> REPAIR_KIT = ITEMS.registerItem("repair_kit", properties -> new RepairKitItem(properties.stacksTo(8)));
    public static final DeferredItem<BinocularsItem> BINOCULARS = ITEMS.registerItem("binoculars", properties -> new BinocularsItem(properties.stacksTo(1)));

    public static final DeferredItem<GearItem> NIGHT_GOGGLES = ITEMS.registerItem("night_goggles", properties -> new GearItem(EquipmentSlot.HEAD, "night_goggles", true, properties.stacksTo(1)));
    public static final DeferredItem<GearItem> GAS_MASK = ITEMS.registerItem("gas_mask", properties -> new GearItem(EquipmentSlot.HEAD, "gas_mask", false, properties.durability(240).repairable(STEELS)));
    public static final DeferredItem<GearItem> PARACHUTE = ITEMS.registerItem("parachute", properties -> new GearItem(EquipmentSlot.CHEST, "parachute", false, properties.durability(40).repairable(ItemTags.WOOL)));
    public static final DeferredItem<AmmoVestItem> AMMO_VEST = ITEMS.registerItem("ammo_vest", properties -> new AmmoVestItem(properties.stacksTo(1)));
    /** Başlık, ceket, pantolon. Zırh puanı deri kadardır. */
    public static final List<DeferredItem<Item>> CAMO = List.of(camo("camo_hood", ArmorType.HELMET), camo("camo_jacket", ArmorType.CHESTPLATE), camo("camo_trousers", ArmorType.LEGGINGS));

    /** Boya kutuları ve boya sökücü. */
    private static final Map<Paint, DeferredItem<PaintCanItem>> PAINTS = paints();
    public static final DeferredItem<DetonatorItem> DETONATOR = ITEMS.registerItem("detonator", properties -> new DetonatorItem(properties.stacksTo(1)));
    public static final DeferredItem<GuideItem> FIELD_GUIDE = ITEMS.registerItem("field_guide", properties -> new GuideItem(properties.stacksTo(1)));

    private ModItems() {
    }

    private static Map<Gun, DeferredItem<GunItem>> guns() {
        Map<Gun, DeferredItem<GunItem>> guns = new EnumMap<>(Gun.class);
        for (Gun gun : Gun.values()) {
            guns.put(gun, ITEMS.registerItem("gun_" + gun.key(), properties -> new GunItem(gun, properties.stacksTo(1))));
        }
        return guns;
    }

    private static DeferredItem<Item> camo(String name, ArmorType type) {
        Map<ArmorType, Integer> defense = Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3, ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1, ArmorType.BODY, 0);
        ArmorMaterial material = new ArmorMaterial(12, defense, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, ItemTags.LEAVES, ResourceKey.create(EquipmentAssets.ROOT_ID, Barrelworks.id("camo")));
        return ITEMS.registerItem(name, properties -> new Item(properties.humanoidArmor(material, type)));
    }

    private static Map<Paint, DeferredItem<PaintCanItem>> paints() {
        Map<Paint, DeferredItem<PaintCanItem>> all = new EnumMap<>(Paint.class);
        for (Paint paint : Paint.values()) {
            all.put(paint, ITEMS.registerItem(paint.can(), properties -> new PaintCanItem(paint, properties.durability(PaintCanItem.COATS))));
        }
        return all;
    }

    public static PaintCanItem paint(Paint paint) {
        return PAINTS.get(paint).get();
    }

    private static Map<Bomb, DeferredItem<BombItem>> bombs() {
        Map<Bomb, DeferredItem<BombItem>> all = new EnumMap<>(Bomb.class);
        for (Bomb bomb : Bomb.values()) {
            all.put(bomb, ITEMS.registerItem(bomb.item(), properties -> new BombItem(bomb, properties.stacksTo(16))));
        }
        return all;
    }

    public static BombItem bomb(Bomb bomb) {
        return BOMBS.get(bomb).get();
    }

    private static Map<String, DeferredItem<Item>> ammo() {
        Map<String, DeferredItem<Item>> all = new LinkedHashMap<>();
        for (Ammo ammo : Ammo.values()) {
            for (Round round : Round.values()) {
                if (round == Round.BALL || ammo.varied()) {
                    all.put(round.item(ammo), ITEMS.registerItem(round.item(ammo), Item::new));
                }
            }
        }
        return all;
    }

    private static Map<String, DeferredItem<BallisticArmorItem>> armor() {
        Map<String, DeferredItem<BallisticArmorItem>> all = new LinkedHashMap<>();
        for (BallisticSet set : BallisticSet.values()) {
            for (BallisticSet.Piece piece : BallisticSet.Piece.values()) {
                all.put(set.item(piece), ITEMS.registerItem(set.item(piece), properties -> BallisticArmorItem.create(set, piece, properties)));
            }
        }
        return all;
    }

    public static Item armor(BallisticSet set, BallisticSet.Piece piece) {
        return ARMOR.get(set.item(piece)).get();
    }

    public static List<Item> allArmor() {
        return ARMOR.values().stream().map(item -> (Item) item.get()).toList();
    }

    private static Map<String, DeferredItem<Item>> attachments() {
        Map<String, DeferredItem<Item>> all = new LinkedHashMap<>();
        for (String key : Attachment.items()) {
            all.put(key, ITEMS.registerItem("attach_" + key, properties -> new Item(properties.stacksTo(16))));
        }
        return all;
    }

    public static GunItem gun(Gun gun) {
        return GUNS.get(gun).get();
    }

    public static Item ammo(Ammo ammo) {
        return ammo(ammo, Round.BALL);
    }

    /** Çeşidi olmayan mermide hep sıradanı. */
    public static Item ammo(Ammo ammo, Round round) {
        return AMMO.get((ammo.varied() ? round : Round.BALL).item(ammo)).get();
    }

    public static boolean isAmmo(ItemStack stack, Ammo ammo) {
        for (Round round : Round.values()) {
            if (stack.is(ammo(ammo, round))) {
                return true;
            }
        }
        return false;
    }

    public static List<Item> allAmmo() {
        return AMMO.values().stream().map(item -> (Item) item.get()).toList();
    }

    /** Anahtarı verilen eklentinin eşyası; eşyası olmayan (demir nişan gibi) için null. */
    public static Item attachment(String key) {
        DeferredItem<Item> item = ATTACHMENTS.get(key);
        return item == null ? null : item.get();
    }

    public static List<Item> allAttachments() {
        return ATTACHMENTS.values().stream().map(item -> (Item) item.get()).toList();
    }
}
