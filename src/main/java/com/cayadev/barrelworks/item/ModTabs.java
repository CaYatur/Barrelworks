package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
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
                output.accept(ModBlocks.TURRET.get());
                output.accept(ModItems.TARGET_DUMMY.get());
                output.accept(ModBlocks.RANGE_BOARD.get());
            }).build());

    private ModTabs() {
    }
}
