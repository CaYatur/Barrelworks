package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.compat.BagSlot;
import com.cayadev.barrelworks.core.Ammo;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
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
public final class AmmoBoxItem extends Item {
    public static final int SIZE = 9;

    public AmmoBoxItem(Properties properties) {
        super(properties);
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
        NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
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
        if (!level.isClientSide()) {
            ItemStack box = player.getItemInHand(hand);
            player.openMenu(new SimpleMenuProvider((id, inventory, user) -> new Menu(id, inventory, box, hand), box.getHoverName()));
            level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, player.getSoundSource(), 0.4F, 1.4F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        for (ItemStack item : contents(stack)) {
            if (!item.isEmpty()) {
                lines.accept(Component.translatable("barrelworks.box.line", item.getHoverName(), item.getCount()).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** Oyunun tek sıralı sandık ekranı; gözler yalnız mermi alır, açık duran kutunun kendisi yerinden oynamaz. */
    static final class Menu extends ChestMenu {
        private final ItemStack box;
        private final InteractionHand hand;
        private final Inside inside;

        Menu(int id, Inventory inventory, ItemStack box, InteractionHand hand) {
            this(id, inventory, box, hand, new Inside(box));
        }

        private Menu(int id, Inventory inventory, ItemStack box, InteractionHand hand, Inside inside) {
            super(MenuType.GENERIC_9x1, id, inventory, inside, 1);
            this.box = box;
            this.hand = hand;
            this.inside = inside;
            for (int i = 0; i < slots.size(); i++) {
                Slot old = slots.get(i);
                Slot next = old.container == inside ? new BagSlot(inside, i, old.x, old.y, true) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return holds(stack);
                    }
                } : new BagSlot(old.container, old.getContainerSlot(), old.x, old.y, false) {
                    @Override
                    public boolean mayPickup(net.minecraft.world.entity.player.Player player) {
                        return getItem() != box;
                    }
                };
                next.index = i;
                slots.set(i, next);
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return player.getItemInHand(hand) == box;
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
            for (int i = 0; i < SIZE; i++) {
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
