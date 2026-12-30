package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Round;
import com.cayadev.barrelworks.item.AmmoBoxItem;
import com.cayadev.barrelworks.item.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Oyuncunun yedek mermisi: çantadaki mermi ve mühimmat kutularının içi. */
public final class Supply {
    private Supply() {
    }

    public static int count(Inventory inventory, Ammo ammo, Round round) {
        return counts(inventory, ammo)[round.ordinal()];
    }

    /** Çeşit çeşit sayılar, {@link Round} sırasıyla. */
    public static int[] counts(Inventory inventory, Ammo ammo) {
        int[] counts = new int[Round.values().length];
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() instanceof AmmoBoxItem) {
                for (ItemStack inside : AmmoBoxItem.contents(stack)) {
                    add(counts, inside, ammo);
                }
            } else {
                add(counts, stack, ammo);
            }
        }
        return counts;
    }

    private static void add(int[] counts, ItemStack stack, Ammo ammo) {
        if (!stack.isEmpty()) {
            for (Round round : Round.values()) {
                if ((round == Round.BALL || ammo.varied()) && stack.is(ModItems.ammo(ammo, round))) {
                    counts[round.ordinal()] += stack.getCount();
                }
            }
        }
    }

    public static boolean takeOne(Inventory inventory, Item item) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(item)) {
                inventory.removeItem(i, 1);
                return true;
            }
        }
        return false;
    }

    /** Önce çantadan, sonra kutulardan alır. Aldığını döner. */
    static int take(Inventory inventory, Ammo ammo, Round round, int wanted) {
        Item item = ModItems.ammo(ammo, round);
        int left = wanted;
        for (int i = 0; i < inventory.getContainerSize() && left > 0; i++) {
            if (inventory.getItem(i).is(item)) {
                left -= inventory.removeItem(i, left).getCount();
            }
        }
        for (int i = 0; i < inventory.getContainerSize() && left > 0; i++) {
            ItemStack box = inventory.getItem(i);
            if (box.getItem() instanceof AmmoBoxItem) {
                NonNullList<ItemStack> inside = AmmoBoxItem.contents(box);
                int before = left;
                for (ItemStack stack : inside) {
                    if (left > 0 && stack.is(item)) {
                        int taken = Math.min(left, stack.getCount());
                        stack.shrink(taken);
                        left -= taken;
                    }
                }
                if (left != before) {
                    AmmoBoxItem.store(box, inside);
                    AmmoBoxItem.refresh(inventory.player, box);
                }
            }
        }
        return wanted - left;
    }
}
