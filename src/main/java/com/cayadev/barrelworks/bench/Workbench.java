package com.cayadev.barrelworks.bench;

import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bench.Cost;
import com.cayadev.barrelworks.core.Bench.Recipe;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.item.ModSounds;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Tezgâhta üretim. Ekran yalnız ister; malzemeyi sayan, alan ve eşyayı veren hep sunucudur. */
public final class Workbench {
    /** Tek istekte en çok bu kadar kez üretilir. */
    public static final int MOST = 64;

    private Workbench() {
    }

    /** Malzemeye uyan eşya: kimlik veya # ile başlayan etiket. */
    public static Predicate<ItemStack> matches(String item) {
        if (item.startsWith("#")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.parse(item.substring(1)));
            return stack -> stack.is(tag);
        }
        Item wanted = BuiltInRegistries.ITEM.getValue(Identifier.parse(item));
        return stack -> stack.is(wanted);
    }

    /** Üstte ve çantadaki sayı. */
    public static int count(Inventory inventory, String item) {
        Predicate<ItemStack> matches = matches(item);
        int count = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && matches.test(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void take(Inventory inventory, List<Cost> costs, int times) {
        for (Cost cost : costs) {
            Predicate<ItemStack> matches = matches(cost.item());
            int left = cost.count() * times;
            for (int i = 0; i < inventory.getContainerSize() && left > 0; i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && matches.test(stack)) {
                    left -= inventory.removeItem(i, left).getCount();
                }
            }
        }
    }

    /** Tarifin çıkardığı eşya. Silah tezgâhtan boş çıkar. */
    public static ItemStack result(Recipe recipe) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(recipe.item())), recipe.count());
        if (GunItem.of(stack) != null) {
            GunItem.setState(stack, GunState.emptyFor(GunItem.of(stack)));
        }
        return stack;
    }

    /** Oyuncunun başında durduğu tezgâhın kademesi, tezgâh yoksa 0. */
    private static int tier(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.level();
        if (player.isSpectator() || !player.isAlive() || !level.isLoaded(pos) || player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 64) {
            return 0;
        }
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof GunBenchBlock ? state.getValue(GunBenchBlock.TIER) : 0;
    }

    /** @return kaç kez üretildi */
    public static int craft(ServerPlayer player, BlockPos pos, String id, int times) {
        Recipe recipe = Bench.get(id);
        if (recipe == null || times <= 0 || tier(player, pos) < recipe.tier()) {
            return 0;
        }
        Inventory inventory = player.getInventory();
        boolean free = player.getAbilities().instabuild;
        int done = Math.min(Math.min(times, MOST), free ? MOST : Bench.times(recipe.costs(), item -> count(inventory, item)));
        if (done <= 0) {
            return 0;
        }
        if (!free) {
            take(inventory, recipe.costs(), done);
        }
        for (int i = 0; i < done; i++) {
            give(player, result(recipe));
        }
        player.level().playSound(null, pos, ModSounds.ATTACH_SNAP.get(), SoundSource.BLOCKS, 0.8F, 0.9F);
        return done;
    }

    public static boolean upgrade(ServerPlayer player, BlockPos pos) {
        int tier = tier(player, pos);
        List<Cost> costs = Bench.upgrade(tier);
        if (tier == 0 || costs.isEmpty()) {
            return false;
        }
        Inventory inventory = player.getInventory();
        if (!player.getAbilities().instabuild) {
            if (Bench.times(costs, item -> count(inventory, item)) < 1) {
                return false;
            }
            take(inventory, costs, 1);
        }
        BlockState state = player.level().getBlockState(pos);
        player.level().setBlock(pos, state.setValue(GunBenchBlock.TIER, tier + 1), Block.UPDATE_ALL);
        player.level().playSound(null, pos, ModSounds.BOLT_RELEASE.get(), SoundSource.BLOCKS, 1, 0.8F);
        return true;
    }

    /** Çantaya koyar, sığmayanı ayağının dibine bırakır. */
    public static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack) || !stack.isEmpty()) {
            player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
    }
}
