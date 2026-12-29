package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bench.Cost;
import com.cayadev.barrelworks.core.Bench.Recipe;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Round;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.Supply;
import com.cayadev.barrelworks.item.AmmoBoxItem;
import com.cayadev.barrelworks.item.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/** Tezgâh, tarifler, mermi çeşitleri, mühimmat kutusu, boş kovan ve toplama silahlar. */
final class BenchRange {
    private static final BlockPos AT = new BlockPos(2, GunRange.Y, 1);

    private final Driver d;
    private final Bot a;

    BenchRange(Driver d, Bot a) {
        this.d = d;
        this.a = a;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    void run() throws Exception {
        d.run(() -> {
            GunRange.platform(level());
            a.join();
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.teleportTo(level(), 0.5, GunRange.Y, 0.5, java.util.Set.of(), 0, 0, true);
            level().setBlockAndUpdate(AT, ModBlocks.GUN_BENCH.get().defaultBlockState());
        });
        d.ticks(30);
        craftingTable();
        everyRecipe();
        refusals();
        upgrades();
        rounds();
        box();
        casings();
        makeshift();
        d.run(a::leave);
    }

    private void clear() {
        a.player.getInventory().clearContent();
        level().getEntitiesOfClass(ItemEntity.class, new AABB(AT).inflate(40)).forEach(Entity::discard);
    }

    private int count(String item) {
        return Workbench.count(a.player.getInventory(), item);
    }

    /** Maliyetin tamamını, etiketlerde ilk uyan eşyayla verir. */
    private void pay(List<Cost> costs) {
        for (Cost cost : costs) {
            var matches = Workbench.matches(cost.item());
            ItemStack one = BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(matches).findFirst().orElseThrow(() -> new IllegalStateException(cost.item()));
            for (int left = cost.count(); left > 0; ) {
                ItemStack stack = one.copyWithCount(Math.min(left, one.getMaxStackSize()));
                left -= stack.getCount();
                a.player.getInventory().add(stack);
            }
        }
    }

    private void tier(int tier) {
        level().setBlockAndUpdate(AT, ModBlocks.GUN_BENCH.get().defaultBlockState().setValue(GunBenchBlock.TIER, tier));
    }

    /** Oyunun kendi tarifleri yüklenmiş mi. */
    private void craftingTable() {
        for (String id : List.of("gun_bench", "steel", "gun_bt1", "gun_ct2", "ammo_9mm_by_hand", "ammo_shell_by_hand", "target_dummy")) {
            d.check("tarif yüklü: " + id, () -> d.server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath("barrelworks", id))).isPresent());
        }
    }

    /** Her tarif, malzemesi tam verilince doğru eşyayı doğru sayıda verir ve malzemeden iz bırakmaz. */
    private void everyRecipe() {
        int wrong = 0;
        for (Recipe recipe : Bench.all()) {
            String fault = d.get(() -> {
                clear();
                tier(recipe.tier());
                pay(recipe.costs());
                int done = Workbench.craft(a.player, AT, recipe.id(), 1);
                int got = count(recipe.item());
                int left = recipe.costs().stream().mapToInt(cost -> count(cost.item())).sum();
                return done == 1 && got == recipe.count() && left == 0 ? null : recipe.id() + ": " + done + " kez, " + got + " çıktı, " + left + " arttı";
            });
            if (fault != null) {
                wrong++;
                d.check(fault, false);
            }
        }
        d.note(Bench.all().size() + " tezgâh tarifi denendi, " + wrong + " hatalı");
        d.check("bütün tezgâh tarifleri doğru", wrong == 0);
        d.check("silah tezgâhtan boş çıkar", () -> {
            clear();
            tier(1);
            pay(Bench.get("gun_nt9").costs());
            Workbench.craft(a.player, AT, "gun_nt9", 1);
            return GunItem.loaded(a.player.getInventory().getItem(0)) == 0;
        });
    }

    private void refusals() {
        d.check("malzeme eksikken üretmez", () -> {
            clear();
            tier(3);
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 2));
            return Workbench.craft(a.player, AT, "gun_barrel", 1) == 0 && count("barrelworks:steel") == 2;
        });
        d.check("kademe yetmeyince üretmez", () -> {
            clear();
            tier(1);
            pay(Bench.get("gun_tk4").costs());
            return Workbench.craft(a.player, AT, "gun_tk4", 1) == 0 && count("barrelworks:steel") == 8;
        });
        d.check("tezgâhtan uzaktayken üretmez", () -> {
            clear();
            tier(3);
            pay(Bench.get("gun_barrel").costs());
            a.at(20, GunRange.Y, 0);
            int done = Workbench.craft(a.player, AT, "gun_barrel", 1);
            a.at(0, GunRange.Y, 0);
            return done == 0;
        });
        d.check("uydurma tarif ve sayı bir şey yapmaz", () -> Workbench.craft(a.player, AT, "minecraft:diamond", 1) == 0
                && Workbench.craft(a.player, AT, "gun_barrel", -5) == 0);
        d.check("çok istenince malzeme kadar üretir", () -> {
            clear();
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 14));
            return Workbench.craft(a.player, AT, "gun_barrel", 64) == 4 && count("barrelworks:gun_barrel") == 4 && count("barrelworks:steel") == 2;
        });
        d.check("dolu çantada üretilen yere düşer", () -> {
            clear();
            for (int i = 0; i < 36; i++) {
                a.player.getInventory().setItem(i, new ItemStack(i == 0 ? ModItems.STEEL.get() : Items.DIRT, 64));
            }
            Workbench.craft(a.player, AT, "gun_barrel", 1);
            return level().getEntitiesOfClass(ItemEntity.class, new AABB(AT).inflate(8), item -> item.getItem().is(ModItems.GUN_BARREL.get())).size() == 1;
        });
    }

    private void upgrades() throws Exception {
        d.check("bedelsiz yükselmez", () -> {
            clear();
            tier(1);
            return !Workbench.upgrade(a.player, AT) && level().getBlockState(AT).getValue(GunBenchBlock.TIER) == 1;
        });
        d.check("bedeliyle üçüncü kademeye çıkar, daha ötesi yoktur", () -> {
            pay(Bench.upgrade(1));
            pay(Bench.upgrade(2));
            boolean up = Workbench.upgrade(a.player, AT) && Workbench.upgrade(a.player, AT);
            return up && level().getBlockState(AT).getValue(GunBenchBlock.TIER) == 3 && !Workbench.upgrade(a.player, AT) && a.player.getInventory().isEmpty();
        });
        d.run(() -> level().destroyBlock(AT, true, a.player));
        d.ticks(5);
        d.check("kırılan tezgâhın kademesi eşyasında kalır", () -> {
            List<ItemEntity> items = level().getEntitiesOfClass(ItemEntity.class, new AABB(AT).inflate(6));
            d.note("kırılan tezgâhtan düşen: " + items.stream().map(item -> item.getItem() + " " + item.getItem().getComponentsPatch()).toList());
            if (items.size() != 1) {
                return false;
            }
            a.player.setItemInHand(InteractionHand.MAIN_HAND, items.get(0).getItem().copy());
            items.get(0).discard();
            var done = a.use(AT.below(), net.minecraft.core.Direction.UP);
            d.note("yerine konunca: " + done + " " + level().getBlockState(AT));
            return level().getBlockState(AT).is(ModBlocks.GUN_BENCH.get()) && level().getBlockState(AT).getValue(GunBenchBlock.TIER) == 3;
        });
    }

    private GunState state() {
        return GunItem.state(a.player.getMainHandItem());
    }

    private void rounds() throws Exception {
        d.run(() -> {
            clear();
            a.player.getInventory().setSelectedSlot(0);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.TK4));
            Guns.get().cycleRound(a.player);
        });
        d.check("başka çeşit yokken çeşit değişmez", () -> state().pick() == Round.BALL);
        d.run(() -> {
            a.player.getInventory().setItem(5, new ItemStack(ModItems.ammo(Ammo.NATO_556, Round.AP), 40));
            Guns.get().cycleRound(a.player);
        });
        d.ticks(50);
        d.check("çeşit değişince silah onunla dolar, eskisi çantaya döner", () -> state().round() == Round.AP && state().totalRounds() == 30
                && Supply.count(a.player.getInventory(), Ammo.NATO_556, Round.BALL) == 31 && Supply.count(a.player.getInventory(), Ammo.NATO_556, Round.AP) == 10);
        d.run(() -> Guns.get().cycleRound(a.player));
        d.ticks(70);
        d.check("geri dönünce sıradan mermi dolar", () -> state().round() == Round.BALL && state().totalRounds() == 30
                && Supply.count(a.player.getInventory(), Ammo.NATO_556, Round.AP) == 40);
        d.run(() -> {
            clear();
            GunItem.setState(a.player.getMainHandItem(), GunState.emptyFor(Gun.PG12));
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.PG12));
            Guns.get().cycleRound(a.player);
        });
        d.check("av fişeğinin çeşidi yoktur", () -> state().pick() == Round.BALL);
    }

    private void box() throws Exception {
        d.run(() -> {
            clear();
            ItemStack box = new ItemStack(ModItems.AMMO_BOX.get());
            NonNullList<ItemStack> inside = AmmoBoxItem.contents(box);
            inside.set(3, new ItemStack(ModItems.ammo(Ammo.NATO_556), 20));
            AmmoBoxItem.store(box, inside);
            ItemStack gun = new ItemStack(ModItems.gun(Gun.TK4));
            GunItem.setState(gun, GunState.emptyFor(Gun.TK4));
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun);
            a.player.getInventory().setItem(9, box);
            a.player.getInventory().setItem(10, new ItemStack(ModItems.ammo(Ammo.NATO_556), 4));
            Guns.get().reload(a.player);
        });
        d.ticks(60);
        d.check("silah önce çantadan, sonra kutudan dolar", () -> state().totalRounds() == 24 && Supply.count(a.player.getInventory(), Ammo.NATO_556, Round.BALL) == 0);
        d.run(() -> {
            clear();
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.AMMO_BOX.get()));
            a.player.getInventory().setItem(9, new ItemStack(Items.DIRT, 5));
            a.player.getInventory().setItem(10, new ItemStack(ModItems.ammo(Ammo.NINE_MM), 64));
            a.player.getMainHandItem().use(level(), a.player, InteractionHand.MAIN_HAND);
        });
        d.check("kutu yalnız mermi alır ve içindekini saklar", () -> {
            var menu = a.player.containerMenu;
            // Çantanın ilk iki gözü menüde 9 ve 10 numaradır; Shift+tık.
            menu.clicked(9, 0, ContainerInput.QUICK_MOVE, a.player);
            menu.clicked(10, 0, ContainerInput.QUICK_MOVE, a.player);
            NonNullList<ItemStack> inside = AmmoBoxItem.contents(a.player.getMainHandItem());
            int ammo = inside.stream().filter(stack -> stack.is(ModItems.ammo(Ammo.NINE_MM))).mapToInt(ItemStack::getCount).sum();
            boolean dirt = inside.stream().anyMatch(stack -> stack.is(Items.DIRT));
            return ammo == 64 && !dirt && count("minecraft:dirt") == 5;
        });
        d.check("açık kutunun kendisi içine konamaz", () -> {
            var menu = a.player.containerMenu;
            for (int i = 9; i < menu.slots.size(); i++) {
                if (menu.slots.get(i).getItem().getItem() instanceof AmmoBoxItem) {
                    menu.clicked(i, 0, ContainerInput.QUICK_MOVE, a.player);
                }
            }
            boolean held = a.player.getMainHandItem().getItem() instanceof AmmoBoxItem;
            a.player.closeContainer();
            return held;
        });
    }

    private void casings() throws Exception {
        d.run(() -> {
            clear();
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.TK4));
        });
        d.ticks(10);
        int fired = 0;
        while (fired < 20) {
            int before = d.get(() -> GunItem.loaded(a.player.getMainHandItem()));
            d.run(() -> Guns.get().shoot(a.player));
            d.ticks(3);
            fired += before - d.get(() -> GunItem.loaded(a.player.getMainHandItem()));
        }
        d.ticks(40);
        int dropped = d.get(() -> count("barrelworks:casing") + level().getEntitiesOfClass(ItemEntity.class, new AABB(AT).inflate(12), item -> item.getItem().is(ModItems.CASING.get()))
                .stream().mapToInt(item -> item.getItem().getCount()).sum());
        d.check("yirmi atış yirmi kovan bırakır: " + dropped, dropped == 20);
        d.run(() -> {
            clear();
            BarrelworksConfig.DROP_CASINGS.set(false);
        });
        for (int i = 0; i < 6; i++) {
            d.run(() -> Guns.get().shoot(a.player));
            d.ticks(3);
        }
        d.check("ayar kapalıyken kovan düşmez", () -> level().getEntitiesOfClass(ItemEntity.class, new AABB(AT).inflate(12)).isEmpty() && count("barrelworks:casing") == 0);
        d.run(() -> BarrelworksConfig.DROP_CASINGS.set(true));
    }

    private void makeshift() throws Exception {
        for (Gun gun : List.of(Gun.BT1, Gun.CT2)) {
            d.run(() -> {
                clear();
                ItemStack stack = new ItemStack(ModItems.gun(gun));
                GunItem.setState(stack, GunState.emptyFor(gun));
                a.player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                a.player.getInventory().setItem(9, new ItemStack(ModItems.ammo(gun.ammo()), 5));
                Guns.get().reload(a.player);
            });
            d.ticks(gun.emptyReloadTicks() + 5);
            d.check(gun.key() + " dolar", () -> GunItem.loaded(a.player.getMainHandItem()) == gun.clip());
            for (int i = 0; i < gun.clip(); i++) {
                d.run(() -> Guns.get().shoot(a.player));
                d.ticks(25);
            }
            d.check(gun.key() + " bütün mermisini atar", () -> GunItem.loaded(a.player.getMainHandItem()) == 0);
            d.check(gun.key() + " eklenti almaz", () -> {
                a.player.setGameMode(GameType.CREATIVE);
                Guns.get().refit(a.player, 1, 1);
                Guns.get().refit(a.player, 2, 1);
                a.player.setGameMode(GameType.SURVIVAL);
                return state().muzzle().ordinal() == 0 && state().mag().ordinal() == 0;
            });
        }
        d.run(() -> level().setBlock(AT, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL));
    }
}
