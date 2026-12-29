package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.TargetDummyItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 11 silah, 7 mermi türü ve hedef kuklası. */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Barrelworks.ID);

    private static final Map<Gun, DeferredItem<GunItem>> GUNS = guns();
    private static final Map<Ammo, DeferredItem<Item>> AMMO = ammo();

    public static final DeferredItem<TargetDummyItem> TARGET_DUMMY = ITEMS.registerItem("target_dummy",
            properties -> new TargetDummyItem(properties.stacksTo(16)));

    private ModItems() {
    }

    private static Map<Gun, DeferredItem<GunItem>> guns() {
        Map<Gun, DeferredItem<GunItem>> guns = new EnumMap<>(Gun.class);
        for (Gun gun : Gun.values()) {
            guns.put(gun, ITEMS.registerItem("gun_" + gun.key(), properties -> new GunItem(gun, properties.stacksTo(1))));
        }
        return guns;
    }

    private static Map<Ammo, DeferredItem<Item>> ammo() {
        Map<Ammo, DeferredItem<Item>> all = new EnumMap<>(Ammo.class);
        for (Ammo ammo : Ammo.values()) {
            all.put(ammo, ITEMS.registerItem(ammo.item(), properties -> new Item(properties)));
        }
        return all;
    }

    public static GunItem gun(Gun gun) {
        return GUNS.get(gun).get();
    }

    public static Item ammo(Ammo ammo) {
        return AMMO.get(ammo).get();
    }
}
