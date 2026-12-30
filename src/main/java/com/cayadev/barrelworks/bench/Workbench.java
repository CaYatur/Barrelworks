package com.cayadev.barrelworks.bench;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bench.Cost;
import com.cayadev.barrelworks.core.Bench.Recipe;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Repairs;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.item.BallisticArmorItem;
import com.cayadev.barrelworks.item.ModSounds;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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
    private static final String STEEL = "barrelworks:steel";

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

    /** Sunucunun kapattığı silah ve eşya üretilemez. */
    public static boolean allowed(Recipe recipe) {
        return BarrelworksConfig.enabled(GunItem.of(result(recipe))) && BarrelworksConfig.allowed(recipe.item().substring(recipe.item().indexOf(':') + 1));
    }

    /** @return kaç kez üretildi */
    public static int craft(ServerPlayer player, BlockPos pos, String id, int times) {
        Recipe recipe = Bench.get(id);
        if (recipe == null || !allowed(recipe) || times <= 0 || tier(player, pos) < recipe.tier()) {
            return 0;
        }
        Inventory inventory = player.getInventory();
        boolean free = player.getAbilities().instabuild;
        int done = Math.min(Math.min(times, MOST), free ? MOST : Bench.times(recipe.costs(), item -> count(inventory, item)));
        if (done <= 0) {
            return 0;
        }
        if (recipe.base() != null) {
            return raise(player, pos, recipe, free) ? 1 : 0;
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

    /** Zırh parçasını üst seviyeye çevirir: büyüleri, adı ve yıpranması kalır, giyiliyse üstünde kalır. */
    private static boolean raise(ServerPlayer player, BlockPos pos, Recipe recipe, boolean free) {
        Inventory inventory = player.getInventory();
        Predicate<ItemStack> base = matches(recipe.base());
        int slot = -1;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            // Aynı parçadan birkaç tane varsa büyülü olan yükselir.
            if (base.test(inventory.getItem(i)) && (slot < 0 || inventory.getItem(i).isEnchanted() && !inventory.getItem(slot).isEnchanted())) {
                slot = i;
            }
        }
        if (slot < 0) {
            if (free) {
                give(player, result(recipe));
            }
            return free;
        }
        if (!free) {
            take(inventory, recipe.costs().stream().filter(cost -> !cost.item().equals(recipe.base())).toList(), 1);
        }
        inventory.setItem(slot, inventory.getItem(slot).transmuteCopy(result(recipe).getItem(), 1));
        player.level().playSound(null, pos, ModSounds.ATTACH_SNAP.get(), SoundSource.BLOCKS, 0.8F, 0.8F);
        return true;
    }

    /** Eşyayı yepyeni yapmanın çeliği; tezgâhta onarılmayan veya sağlam eşyada 0. */
    public static int repairSteel(ItemStack stack) {
        if (stack.getItem() instanceof BallisticArmorItem) {
            return Repairs.steel(stack.getDamageValue(), stack.getMaxDamage());
        }
        Gun gun = GunItem.of(stack);
        return gun == null ? 0 : Repairs.steel(GunItem.state(stack).fired(), gun.life());
    }

    /** Kalan sağlamlık, yüzde. */
    public static int condition(ItemStack stack) {
        Gun gun = GunItem.of(stack);
        double worn = gun != null ? (double) GunItem.state(stack).fired() / gun.life() : stack.getMaxDamage() <= 0 ? 0 : (double) stack.getDamageValue() / stack.getMaxDamage();
        return (int) Math.round(100 * (1 - Math.min(1, worn)));
    }

    /** Çantadaki veya giyilen eşyayı onarır; çelik tam yetmezse yettiği kadar. */
    public static boolean repair(ServerPlayer player, BlockPos pos, int slot) {
        Inventory inventory = player.getInventory();
        if (tier(player, pos) == 0 || slot < 0 || slot >= inventory.getContainerSize()) {
            return false;
        }
        ItemStack stack = inventory.getItem(slot);
        int need = repairSteel(stack);
        int steel = player.getAbilities().instabuild ? need : Math.min(need, count(inventory, STEEL));
        if (steel <= 0) {
            return false;
        }
        Gun gun = GunItem.of(stack);
        if (gun != null) {
            GunState state = GunItem.state(stack);
            GunItem.setState(stack, state.withFired(Repairs.after(state.fired(), gun.life(), steel)));
        } else {
            stack.setDamageValue(Repairs.after(stack.getDamageValue(), stack.getMaxDamage(), steel));
        }
        if (!player.getAbilities().instabuild) {
            take(inventory, List.of(new Cost(STEEL, steel)), 1);
        }
        player.level().playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1);
        return true;
    }

    /** Onarım setinin bir kullanımı. */
    public static void patch(ItemStack stack) {
        Gun gun = GunItem.of(stack);
        if (gun != null) {
            GunState state = GunItem.state(stack);
            GunItem.setState(stack, state.withFired(Repairs.kit(state.fired(), gun.life())));
        } else {
            stack.setDamageValue(Repairs.kit(stack.getDamageValue(), stack.getMaxDamage()));
        }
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
