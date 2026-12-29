package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Ammo;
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
                for (Ammo ammo : Ammo.values()) {
                    output.accept(ModItems.ammo(ammo));
                }
                output.accept(ModItems.TARGET_DUMMY.get());
            }).build());

    private ModTabs() {
    }
}
