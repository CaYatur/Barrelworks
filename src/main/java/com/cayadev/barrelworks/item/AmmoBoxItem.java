package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.compat.BagSlot;
import com.cayadev.barrelworks.core.Ammo;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Mühimmat kutusu: dokuz göz, yalnız mermi. Elde sağ tıkla açılır; çantadayken silahlar içinden de dolar. */
public class AmmoBoxItem extends Item {
    /** Bir sıra göz. */
    private static final int ROW = 9;

    private final int rows;

    public AmmoBoxItem(int rows, Properties properties) {
        super(properties);
        this.rows = rows;
    }

    private static int size(ItemStack box) {
        return box.getItem() instanceof AmmoBoxItem item ? item.rows * ROW : ROW;
    }

    public static boolean holds(ItemStack stack) {
        for (Ammo ammo : Ammo.values()) {
            if (ModItems.isAmmo(stack, ammo)) {
                return true;
            }
        }
        return false;
    }

    public static NonNullList<ItemStack> contents(ItemStack box) {
        NonNullList<ItemStack> items = NonNullList.withSize(size(box), ItemStack.EMPTY);
        box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items;
    }

    public static void store(ItemStack box, List<ItemStack> items) {
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    /**
     * Kutu ekranda açıkken silah içinden mermi aldıysa ekran da yenilenir. Yenilenmezse ekrandaki ilk oynatışta eski
     * içerik geri yazılır, mermi çoğalırdı.
     */
    public static void refresh(Player player, ItemStack box) {
        if (player.containerMenu instanceof Menu menu && menu.box == box) {
            menu.inside.read();
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        open(player, () -> player.getItemInHand(hand));
        return InteractionResult.SUCCESS;
    }

    /** @param where kutunun durduğu yer; ekran açıkken kutu oradan giderse ekran kapanır */
    static void open(Player player, Supplier<ItemStack> where) {
        if (!player.level().isClientSide()) {
            ItemStack box = where.get();
            player.openMenu(new SimpleMenuProvider((id, inventory, user) -> new Menu(id, inventory, box, where), box.getHoverName()));
            player.level().playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, player.getSoundSource(), 0.4F, 1.4F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        for (ItemStack item : contents(stack)) {
            if (!item.isEmpty()) {
                lines.accept(Component.translatable("barrelworks.box.line", item.getHoverName(), item.getCount()).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** Oyunun sandık ekranı; gözler yalnız mermi alır. Cephane sandığı da bunu kullanır. */
    public static AbstractContainerMenu menu(MenuType<?> type, int id, Inventory inventory, Container inside, int rows) {
        return new AmmoMenu(type, id, inventory, inside, rows, ItemStack.EMPTY);
    }

    private static class AmmoMenu extends ChestMenu {
        AmmoMenu(MenuType<?> type, int id, Inventory inventory, Container inside, int rows, ItemStack locked) {
            super(type, id, inventory, inside, rows);
            for (int i = 0; i < slots.size(); i++) {
                Slot old = slots.get(i);
                Slot next = old.container == inside ? new BagSlot(inside, i, old.x, old.y, true) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return holds(stack);
                    }
                } : new BagSlot(old.container, old.getContainerSlot(), old.x, old.y, false) {
                    @Override
                    public boolean mayPickup(Player player) {
                        return getItem().isEmpty() || getItem() != locked;
                    }
                };
                next.index = i;
                slots.set(i, next);
            }
        }
    }

    /** Eldeki veya giyilen kutunun ekranı; açık duran kutunun kendisi yerinden oynamaz. */
    static final class Menu extends AmmoMenu {
        private final ItemStack box;
        private final Supplier<ItemStack> where;
        private final Inside inside;

        Menu(int id, Inventory inventory, ItemStack box, Supplier<ItemStack> where) {
            this(id, inventory, box, where, new Inside(box));
        }

        private Menu(int id, Inventory inventory, ItemStack box, Supplier<ItemStack> where, Inside inside) {
            super(size(box) == ROW ? MenuType.GENERIC_9x1 : MenuType.GENERIC_9x2, id, inventory, inside, size(box) / ROW, box);
            this.box = box;
            this.where = where;
            this.inside = inside;
        }

        @Override
        public boolean stillValid(Player player) {
            return where.get() == box;
        }
    }

    private static final class Inside extends SimpleContainer {
        private final ItemStack box;
        private boolean ready;

        Inside(ItemStack box) {
            super(contents(box).toArray(ItemStack[]::new));
            this.box = box;
            this.ready = true;
        }

        /** Kutunun şimdiki içeriğini alır, geri yazmaz. */
        void read() {
            ready = false;
            NonNullList<ItemStack> now = contents(box);
            for (int i = 0; i < now.size(); i++) {
                setItem(i, now.get(i));
            }
            ready = true;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return holds(stack);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (ready) {
                store(box, getItems());
            }
        }
    }
}
