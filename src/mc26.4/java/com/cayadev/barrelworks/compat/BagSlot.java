package com.cayadev.barrelworks.compat;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

/** Ekrandaki göz. */
public class BagSlot extends Slot {
    /** @param inside eşyanın kendi gözü mü, oyuncunun çantası mı */
    public BagSlot(Container container, int slot, int x, int y, boolean inside) {
        super(container, slot, x, y, inside ? Section.CONTAINER : slot < 9 ? Section.HOTBAR : Section.INVENTORY);
    }
}
