package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.item.ModComponents;
import com.cayadev.barrelworks.item.ModItems;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Silah eşyası. Tetik ve nişan istemcide yakalanır; eşyanın kendi sağ tıkı bir şey yapmaz. */
public final class GunItem extends Item {
    private final Gun gun;

    public GunItem(Gun gun, Properties properties) {
        super(properties);
        this.gun = gun;
    }

    public Gun gun() {
        return gun;
    }

    public static Gun of(ItemStack stack) {
        return stack.getItem() instanceof GunItem item ? item.gun : null;
    }

    /** Dolu silah: yaratıcı menüdeki ve komutla verilen hâli. */
    public static ItemStack full(Gun gun) {
        ItemStack stack = new ItemStack(ModItems.gun(gun));
        setState(stack, GunState.defaultFor(gun));
        return stack;
    }

    /** Silahın durumu; üstünde kayıt yoksa dolu ve eklentisiz sayılır. */
    public static GunState state(ItemStack stack) {
        Gun gun = of(stack);
        if (gun == null) {
            return null;
        }
        GunState state = stack.get(ModComponents.GUN_STATE.get());
        return state == null ? GunState.defaultFor(gun) : state.fitted(gun);
    }

    public static void setState(ItemStack stack, GunState state) {
        stack.set(ModComponents.GUN_STATE.get(), state);
    }

    public static Paint paint(ItemStack stack) {
        return stack.getOrDefault(ModComponents.PAINT.get(), Paint.NONE);
    }

    public static void setPaint(ItemStack stack, Paint paint) {
        if (paint == Paint.NONE) {
            stack.remove(ModComponents.PAINT.get());
        } else {
            stack.set(ModComponents.PAINT.get(), paint);
        }
    }

    /** Şarjör ve namludaki toplam mermi. */
    public static int loaded(ItemStack stack) {
        GunState state = state(stack);
        return state == null ? 0 : state.totalRounds();
    }

    /** Sunucunun kapattığı silah hiçbir yerde üretilemez, yaratıcı sekmede de görünmez. */
    @Override
    public boolean isEnabled(FeatureFlagSet features) {
        return super.isEnabled(features) && (!BarrelworksConfig.SERVER.isLoaded() || BarrelworksConfig.enabled(gun));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack next, boolean slotChanged) {
        return slotChanged || !old.is(next.getItem());
    }

    /** Yıpranan silahın altında oyunun sağlamlık çubuğu. */
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return Workbench.condition(stack) < 100;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13F * Workbench.condition(stack) / 100);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(Workbench.condition(stack) / 300F, 1, 1);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        GunText.tooltip(gun, state(stack)).forEach(lines);
    }
}
