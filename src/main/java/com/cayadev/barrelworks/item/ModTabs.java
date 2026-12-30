package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Paint;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import com.cayadev.barrelworks.gun.GunItem;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Yaratıcı menüdeki sekme. Silahlar dolu gelir. */
public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Barrelworks.ID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.barrelworks"))
            .icon(() -> new ItemStack(ModItems.gun(Gun.TK4)))
            .displayItems((parameters, output) -> {
                Consumer<Item> add = item -> {
                    if (BarrelworksConfig.allowed(BuiltInRegistries.ITEM.getKey(item).getPath())) {
                        output.accept(item);
                    }
                };
                for (Gun gun : Gun.values()) {
                    output.accept(GunItem.full(gun));
                }
                ModItems.allAmmo().forEach(output::accept);
                output.accept(ModItems.AMMO_BOX.get());
                output.accept(ModItems.CASING.get());
                output.accept(ModBlocks.GUN_BENCH.get());
                output.accept(ModItems.STEEL.get());
                output.accept(ModItems.GUN_BARREL.get());
                output.accept(ModItems.GUN_ACTION.get());
                output.accept(ModItems.BALLISTIC_FABRIC.get());
                ModItems.allAttachments().forEach(output::accept);
                ModItems.allArmor().forEach(output::accept);
                output.accept(ModItems.BANDAGE.get());
                for (Bomb bomb : Bomb.values()) {
                    output.accept(ModItems.bomb(bomb));
                }
                List.of(ModItems.COMBAT_KNIFE.get(), ModItems.MEDKIT.get(), ModItems.ADRENALINE.get(), ModItems.REPAIR_KIT.get(), ModItems.BINOCULARS.get(),
                        ModItems.NIGHT_GOGGLES.get(), ModItems.GAS_MASK.get(), ModItems.AMMO_VEST.get(), ModItems.PARACHUTE.get()).forEach(add);
                ModItems.CAMO.forEach(piece -> add.accept(piece.get()));
                for (Paint paint : Paint.values()) {
                    add.accept(ModItems.paint(paint));
                }
                List.of(ModBlocks.SANDBAG, ModBlocks.BARBED_WIRE, ModBlocks.GUN_RACK, ModBlocks.AMMO_CRATE, ModBlocks.LANDMINE, ModBlocks.REMOTE_CHARGE)
                        .forEach(block -> add.accept(block.get().asItem()));
                add.accept(ModItems.DETONATOR.get());
                output.accept(ModBlocks.TURRET.get());
                output.accept(ModItems.TARGET_DUMMY.get());
                output.accept(ModBlocks.RANGE_BOARD.get());
                output.accept(ModItems.FIELD_GUIDE.get());
            }).build());

    private ModTabs() {
    }
}
