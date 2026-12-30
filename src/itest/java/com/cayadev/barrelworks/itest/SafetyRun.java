package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.gun.BombEntity;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.RangeTargetEntity;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import com.cayadev.barrelworks.item.AmmoBoxItem;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import com.cayadev.barrelworks.world.TurretEntity;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Şüpheci denemeler: eşya çoğalır mı kaybolur mu, sunucu istemcinin uydurduğuna inanır mı, yüklü olmayan dünyaya ateş
 * edince ne olur, ayarların uçları oyunu bozar mı.
 */
final class SafetyRun {
    private static final int Y = GunRange.Y;
    private static final BlockPos BENCH = new BlockPos(-2, Y, 0);
    private final Driver d;
    private final Bot a;
    private final Bot b;

    SafetyRun(Driver d, Bot a, Bot b) {
        this.d = d;
        this.a = a;
        this.b = b;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    void run() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("gamerule natural_health_regeneration false");
        d.console("gamerule keep_inventory false");
        d.run(() -> {
            GunRange.platform(level());
            for (Bot bot : List.of(a, b)) {
                bot.join();
                bot.player.setGameMode(GameType.SURVIVAL);
                bot.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), -90, 0, true);
            }
            b.at(0, Y, 6);
            level().setBlockAndUpdate(BENCH, ModBlocks.GUN_BENCH.get().defaultBlockState().setValue(GunBenchBlock.TIER, 3));
        });
        d.ticks(40);
        part("mühimmat kutusu", this::box);
        part("yarım kalan doldurma", this::reload);
        part("dolu çanta", this::fullBag);
        part("uydurma istekler", this::lies);
        part("dünyanın ucu", this::edge);
        part("poligon hedefi", this::target);
        part("macera ve izleyici", this::modes);
        part("totem ve ölüm", this::totem);
        part("ayarların uçları", this::settings);
        part("tezgâhta iki oyuncu", this::two);
        part("taret", this::turret);
        part("yazılar", this::texts);
        d.run(() -> {
            a.leave();
            b.leave();
        });
    }

    private interface Part {
        void run() throws Exception;
    }

    /** Bir bölümün çökmesi ötekileri durdurmaz. */
    private void part(String name, Part part) {
        try {
            part.run();
        } catch (Exception e) {
            d.note(name + " yarıda kaldı: " + e);
            d.check(name + " sonuna kadar koşar", false);
        }
    }

    private void clean(Bot bot) {
        bot.player.closeContainer();
        bot.player.getInventory().clearContent();
        bot.player.getInventory().setSelectedSlot(0);
        level().getEntitiesOfClass(ItemEntity.class, new AABB(BENCH).inflate(60)).forEach(ItemEntity::discard);
    }

    private static ItemStack gun(Gun gun, GunState state) {
        ItemStack stack = new ItemStack(ModItems.gun(gun));
        GunItem.setState(stack, state);
        return stack;
    }

    private static int inside(ItemStack stack, Item item) {
        int count = stack.is(item) ? stack.getCount() : 0;
        if (stack.getItem() instanceof AmmoBoxItem) {
            for (ItemStack each : AmmoBoxItem.contents(stack)) {
                count += each.is(item) ? each.getCount() : 0;
            }
        }
        Gun gun = GunItem.of(stack);
        return gun != null && ModItems.ammo(gun.ammo()) == item ? count + GunItem.state(stack).totalRounds() : count;
    }

    /** Dünyadaki bütün mermi: çantada, kutuda, silahın içinde, yerde. */
    private int all(Item item) {
        int count = 0;
        for (ServerPlayer player : level().players()) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                count += inside(player.getInventory().getItem(i), item);
            }
            count += inside(player.containerMenu.getCarried(), item);
        }
        for (ItemEntity entity : level().getEntitiesOfClass(ItemEntity.class, new AABB(BENCH).inflate(60))) {
            count += inside(entity.getItem(), item);
        }
        return count;
    }

    private static Item ball() {
        return ModItems.ammo(Ammo.NATO_556);
    }

    // --- Mühimmat kutusu açıkken doldurma

    private void box() throws Exception {
        d.run(() -> {
            clean(a);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.emptyFor(Gun.TK4)));
            ItemStack box = new ItemStack(ModItems.AMMO_BOX.get());
            NonNullList<ItemStack> items = NonNullList.withSize(AmmoBoxItem.SIZE, ItemStack.EMPTY);
            items.set(0, new ItemStack(ball(), 64));
            items.set(1, new ItemStack(ball(), 20));
            AmmoBoxItem.store(box, items);
            a.player.setItemInHand(InteractionHand.OFF_HAND, box);
            Guns.get().reload(a.player);
            a.player.gameMode.useItem(a.player, level(), box, InteractionHand.OFF_HAND);
        });
        d.ticks(Gun.TK4.emptyReloadTicks() + 15);
        d.check("kutu açıkken silah içinden dolar", () -> GunItem.state(a.player.getMainHandItem()).totalRounds() == 30);
        d.check("açık ekran eksilen mermiyi gösterir", () -> a.player.containerMenu.getSlot(0).getItem().getCount() == 34);
        d.run(() -> {
            // İkinci yığını birinciye taşımak eski içeriği geri yazdırmamalı.
            a.player.containerMenu.clicked(1, 0, ContainerInput.PICKUP, a.player);
            a.player.containerMenu.clicked(2, 0, ContainerInput.PICKUP, a.player);
            a.player.closeContainer();
        });
        int count = d.get(() -> all(ball()));
        d.check("kutu açıkken doldurmak mermiyi çoğaltmaz: " + count, count == 84);
        d.check("kutunun içine kutu ve silah girmez", () -> !AmmoBoxItem.holds(new ItemStack(ModItems.AMMO_BOX.get())) && !AmmoBoxItem.holds(GunItem.full(Gun.TK4)));
        d.run(() -> {
            // Kutu ekranı açıkken kutu elden giderse ekran kapanır.
            a.player.gameMode.useItem(a.player, level(), a.player.getOffhandItem(), InteractionHand.OFF_HAND);
            ItemStack box = a.player.getOffhandItem();
            a.player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            a.player.getInventory().setItem(5, box);
        });
        d.ticks(3);
        d.check("kutu elden gidince ekranı kapanır", () -> a.player.containerMenu == a.player.inventoryMenu);
        d.check("ve içindekiler durur", () -> all(ball()) == 84);
    }

    // --- Doldururken silahın başına gelenler

    private void loading() {
        clean(a);
        a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.emptyFor(Gun.TK4)));
        a.player.getInventory().setItem(3, gun(Gun.TK4, GunState.emptyFor(Gun.TK4)));
        a.player.getInventory().setItem(9, new ItemStack(ball(), 50));
        Guns.get().reload(a.player);
    }

    private void reload() throws Exception {
        d.run(this::loading);
        d.ticks(10);
        d.run(() -> a.player.getInventory().setSelectedSlot(3));
        d.ticks(Gun.TK4.emptyReloadTicks() + 10);
        d.check("silah değişince doldurma durur, mermi yerinde kalır", () -> all(ball()) == 50 && GunItem.state(a.player.getMainHandItem()).totalRounds() == 0
                && GunItem.state(a.player.getInventory().getItem(0)).totalRounds() == 0);
        d.run(this::loading);
        d.ticks(10);
        d.run(() -> a.player.drop(true));
        d.ticks(Gun.TK4.emptyReloadTicks() + 10);
        d.check("doldururken yere atılan silah mermi yutmaz", () -> all(ball()) == 50);
        d.run(this::loading);
        d.ticks(10);
        d.run(() -> a.player.kill(level()));
        d.ticks(Gun.TK4.emptyReloadTicks() + 10);
        d.check("doldururken ölünce mermi eksilmez, çoğalmaz", () -> all(ball()) == 50);
        d.run(() -> {
            a.respawn();
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(5);
        d.run(this::loading);
        d.ticks(10);
        d.run(a::leave);
        d.ticks(5);
        d.run(a::join);
        d.ticks(Gun.TK4.emptyReloadTicks() + 10);
        d.check("doldururken çıkıp girince mermi aynı kalır", () -> all(ball()) == 50 && GunItem.state(a.player.getMainHandItem()).totalRounds() == 0);
        d.run(() -> {
            loading();
            // Mermi, doldurma bitmeden çantadan alınır.
            a.player.getInventory().setItem(9, new ItemStack(ball(), 7));
        });
        d.ticks(Gun.TK4.emptyReloadTicks() + 10);
        d.check("bitmeden eksilen yedek kadar dolar", () -> all(ball()) == 7 && GunItem.state(a.player.getMainHandItem()).totalRounds() == 7);
        d.run(() -> {
            clean(a);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.emptyFor(Gun.TK4)));
        });
        for (int i = 0; i < 200; i++) {
            d.run(() -> {
                Guns.get().shoot(a.player);
                Guns.get().reload(a.player);
            });
        }
        d.check("mermisiz silah istek yağmuruyla dolmaz", () -> all(ball()) == 0);
        d.run(() -> a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.defaultFor(Gun.TK4))));
        d.ticks(20);
        d.check("boş silahın tetiği, sonra ele alınan dolu silahı ateşlemez", () -> GunItem.state(a.player.getMainHandItem()).totalRounds() == 31);
    }

    // --- Yer yokken

    private void fullBag() throws Exception {
        d.run(() -> {
            clean(a);
            for (int i = 1; i < 36; i++) {
                a.player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
            }
            a.player.getInventory().setItem(1, new ItemStack(ModItems.STEEL.get(), 64));
            a.player.getInventory().setItem(2, new ItemStack(Items.REDSTONE, 64));
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.defaultFor(Gun.TK4).withMag(Gun.TK4, Mag.EXTENDED).withAmmo(42, true)));
        });
        int rounds = d.get(() -> all(ball()));
        d.run(() -> Guns.get().refit(a.player, 2, Mag.STANDARD.ordinal()));
        d.check("çanta doluyken çıkan şarjör ve mermi yere düşer", () -> all(ball()) == rounds && all(ModItems.attachment("extended")) == 1);
        int made = d.get(() -> Workbench.craft(a.player, BENCH, "gun_barrel", 5));
        d.check("çanta doluyken üretilen parça kaybolmaz: " + made, () -> made == 5 && all(ModItems.GUN_BARREL.get()) == 5 && all(ModItems.STEEL.get()) == 49);
    }

    // --- İstemcinin uydurduğu istekler

    private void lies() throws Exception {
        d.run(() -> {
            clean(a);
            a.player.getInventory().setItem(1, new ItemStack(ModItems.STEEL.get(), 64));
            a.player.getInventory().setItem(2, new ItemStack(Items.REDSTONE, 64));
        });
        d.check("olmayan tarif, sıfır ve eksi sayı bir şey üretmez", () -> Workbench.craft(a.player, BENCH, "yok", 1) == 0
                && Workbench.craft(a.player, BENCH, "gun_barrel", 0) == 0 && Workbench.craft(a.player, BENCH, "gun_barrel", -5) == 0);
        d.check("devasa sayı malzeme kadar üretir", () -> Workbench.craft(a.player, BENCH, "gun_barrel", Integer.MAX_VALUE) == 21 && all(ModItems.STEEL.get()) == 1);
        d.check("uzaktaki tezgâh çalışmaz", () -> {
            a.player.getInventory().setItem(1, new ItemStack(ModItems.STEEL.get(), 64));
            a.at(20, Y, 0);
            int made = Workbench.craft(a.player, BENCH, "gun_barrel", 1);
            boolean upgraded = Workbench.upgrade(a.player, BENCH);
            a.at(0, Y, 0);
            return made == 0 && !upgraded;
        });
        d.check("tezgâh olmayan yer çalışmaz", () -> Workbench.craft(a.player, BENCH.above(), "gun_barrel", 1) == 0);
        d.check("düşük kademe üst tarifi yapmaz", () -> {
            level().setBlockAndUpdate(BENCH, level().getBlockState(BENCH).setValue(GunBenchBlock.TIER, 1));
            a.player.setGameMode(GameType.CREATIVE);
            int made = Workbench.craft(a.player, BENCH, "gun_kx338", 1);
            a.player.setGameMode(GameType.SURVIVAL);
            level().setBlockAndUpdate(BENCH, level().getBlockState(BENCH).setValue(GunBenchBlock.TIER, 3));
            return made == 0;
        });
        d.check("olmayan yer onarılmaz", () -> !Workbench.repair(a.player, BENCH, -1) && !Workbench.repair(a.player, BENCH, 9999) && !Workbench.repair(a.player, BENCH, 1));
        d.check("olmayan eklenti silahı değiştirmez", () -> {
            GunState state = GunState.defaultFor(Gun.TK4);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, state));
            for (int[] lie : new int[][] {{0, -1}, {0, 999}, {1, 77}, {2, -3}, {3, 50}, {9, 1}, {-1, 0}}) {
                Guns.get().refit(a.player, lie[0], lie[1]);
            }
            return GunItem.state(a.player.getMainHandItem()).equals(state);
        });
        // Bir tick içinde yüz ateş isteği: silah kendi hızından hızlı ateş etmez.
        d.run(() -> {
            GunItem.setState(a.player.getMainHandItem(), GunState.defaultFor(Gun.TK4));
            a.player.setXRot(-60);
        });
        d.ticks(20);
        // Sunucu takılırsa gerçek süre, sonra yetişirken tick sayısı uzundur; büyüğü geçerlidir.
        long clock = System.nanoTime();
        int from = d.get(() -> level().getServer().getTickCount());
        for (int i = 0; i < 20; i++) {
            d.run(() -> {
                for (int k = 0; k < 100; k++) {
                    Guns.get().shoot(a.player);
                }
            });
            d.ticks(1);
        }
        int fired = d.get(() -> 31 - GunItem.state(a.player.getMainHandItem()).totalRounds());
        double seconds = Math.max((System.nanoTime() - clock) / 1e9, d.get(() -> level().getServer().getTickCount() - from) / 20.0);
        // Saniyede on bir atış, üstüne sunucunun ağ gecikmesine tanıdığı pay.
        d.check("istek yağmuru silahı hızlandırmaz: " + Math.round(seconds * 10) / 10.0 + " saniyede " + fired, fired <= Gun.TK4.rpm() / 60.0 * seconds + 3);
    }

    // --- Yüklü dünyanın dışı

    private void edge() throws Exception {
        d.run(() -> {
            clean(a);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.KX338, GunState.defaultFor(Gun.KX338)));
            a.player.teleportTo(level(), 0.5, 200, 0.5, Set.of(), 180, 1, true);
            a.player.setNoGravity(true);
        });
        d.ticks(100);
        int before = d.get(() -> level().getChunkSource().getLoadedChunksCount());
        d.slowest = 0;
        for (int i = 0; i < 4; i++) {
            int turn = i;
            d.run(() -> {
                a.player.setYRot(turn * 90 + 10);
                a.player.setXRot(1);
                Guns.get().shoot(a.player);
            });
            d.ticks(35);
        }
        int after = d.get(() -> level().getChunkSource().getLoadedChunksCount());
        d.check("ufka ateş etmek yeni bölge yükletmez: " + before + " -> " + after, after <= before);
        d.check("ufka ateş etmek sunucuyu durdurmaz: en yavaş " + d.slowest / 1_000_000 + " ms", d.slowest < 200_000_000L);
        d.run(() -> {
            a.player.setNoGravity(false);
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(40);
    }

    // --- Poligon hedefine zırh giydirmek

    private void target() throws Exception {
        BlockPos at = new BlockPos(2, Y, 3);
        d.run(() -> {
            clean(a);
            level().setBlockAndUpdate(at, ModBlocks.RANGE_BOARD.get().defaultBlockState());
            RangeBoardEntity board = (RangeBoardEntity) level().getBlockEntity(at);
            RangeTargetEntity target = RangeTargetEntity.raise(level(), board, a.player.position().add(1.5, 0, 0), new Vec3(0, 0, 1), 0);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_CHESTPLATE));
            a.player.interactOn(target, InteractionHand.MAIN_HAND, new Vec3(0, 1.2, 0));
            target.discard();
        });
        d.check("poligon hedefi oyuncunun zırhını almaz", () -> all(Items.DIAMOND_CHESTPLATE) == 1);
        d.run(() -> level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()));
    }

    // --- Oyun modları

    private void modes() throws Exception {
        BlockPos glass = new BlockPos(4, Y + 1, 0);
        BlockPos wall = new BlockPos(9, Y, 0);
        d.run(() -> {
            clean(a);
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), -90, 0, true);
            level().setBlockAndUpdate(glass, Blocks.GLASS.defaultBlockState());
            a.player.setGameMode(GameType.ADVENTURE);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.NT9, GunState.defaultFor(Gun.NT9)));
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(glass));
        });
        d.ticks(20);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(5);
        d.check("macera modunda mermi cam kırmaz", () -> level().getBlockState(glass).is(Blocks.GLASS));
        d.run(() -> {
            level().setBlockAndUpdate(glass, Blocks.AIR.defaultBlockState());
            for (BlockPos pos : BlockPos.betweenClosed(wall.offset(0, 0, -2), wall.offset(0, 3, 2))) {
                level().setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
            }
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.RK7, GunState.defaultFor(Gun.RK7)));
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(wall.above()));
        });
        d.ticks(20);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(25);
        d.check("macera modunda roket blok kırmaz", () -> level().getBlockState(wall.above()).is(Blocks.DIRT));
        d.run(() -> {
            a.player.setGameMode(GameType.SPECTATOR);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.defaultFor(Gun.TK4)));
        });
        d.ticks(20);
        d.run(() -> Guns.get().shoot(a.player));
        d.check("izleyici ateş edemez ve üretemez", () -> GunItem.state(a.player.getMainHandItem()).totalRounds() == 31 && Workbench.craft(a.player, BENCH, "gun_barrel", 1) == 0);
        d.run(() -> {
            for (BlockPos pos : BlockPos.betweenClosed(wall.offset(-1, 0, -3), wall.offset(1, 4, 3))) {
                level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(10);
        // Boyut değiştirince nişan açık kalır, silah kilitlenmez.
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.defaultFor(Gun.TK4)));
            Guns.get().setAds(a.player, true);
            Guns.get().reload(a.player);
            ServerLevel nether = d.server.getLevel(Level.NETHER);
            for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-2, 80, -2), new BlockPos(2, 84, 2))) {
                nether.setBlockAndUpdate(pos, pos.getY() == 80 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
            }
            a.player.teleportTo(nether, 0.5, 81, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(30);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(3);
        d.check("başka boyuta geçen silah ateş eder", () -> a.player.level().dimension() == Level.NETHER && GunItem.state(a.player.getMainHandItem()).totalRounds() < 31);
        d.run(() -> {
            Guns.get().setAds(a.player, false);
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(20);
    }

    // --- Totem

    private void totem() throws Exception {
        d.run(() -> {
            clean(a);
            clean(b);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.KX338, GunState.defaultFor(Gun.KX338)));
            b.at(6, Y, 0);
            b.player.setHealth(20);
            b.player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, b.player.position().add(0, 1.1, 0));
        });
        d.ticks(30);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(5);
        d.check("totem öldüren mermiden kurtarır", () -> b.player.isAlive() && b.player.getOffhandItem().isEmpty());
        d.run(() -> {
            b.said.clear();
            b.player.removeAllEffects();
            b.player.setHealth(4);
            b.player.setAbsorptionAmount(0);
            b.at(6, Y, 0);
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, b.player.position().add(0, 1.1, 0));
        });
        d.ticks(35);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(5);
        d.check("ölüm yazısı kimin vurduğunu söyler", () -> b.player.isDeadOrDying() && b.said.stream().anyMatch(text -> text.contains("death.attack.barrelworks.bullet")));
        d.run(() -> {
            b.respawn();
            b.player.teleportTo(level(), 0.5, Y, 6.5, Set.of(), 0, 0, true);
        });
        d.ticks(5);
    }

    // --- Ayarların uçları

    private void settings() throws Exception {
        d.run(() -> {
            clean(a);
            b.at(6, Y, 0);
            b.player.setHealth(20);
            BarrelworksConfig.DAMAGE.set(0.0);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun(Gun.TK4, GunState.defaultFor(Gun.TK4)));
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, b.player.position().add(0, 1.1, 0));
        });
        d.ticks(20);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(5);
        d.check("hasar çarpanı 0 iken mermi can götürmez", () -> b.player.getHealth() == 20);
        d.run(() -> BarrelworksConfig.DAMAGE.set(10.0));
        d.ticks(5);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(5);
        d.check("hasar çarpanı 10 iken tek mermi öldürür", () -> b.player.isDeadOrDying());
        d.run(() -> {
            BarrelworksConfig.DAMAGE.set(1.0);
            b.respawn();
            b.player.teleportTo(level(), 0.5, Y, 6.5, Set.of(), 0, 0, true);
            BarrelworksConfig.DISABLED_GUNS.set(List.of("bt1", "tk4", "uydurma"));
        });
        d.ticks(5);
        d.check("kapalı silah tezgâhta ve çalışma masasında üretilmez", () -> {
            a.player.setGameMode(GameType.CREATIVE);
            int made = Workbench.craft(a.player, BENCH, "gun_tk4", 1);
            a.player.setGameMode(GameType.SURVIVAL);
            return made == 0 && !new ItemStack(ModItems.gun(Gun.BT1)).isItemEnabled(level().enabledFeatures())
                    && new ItemStack(ModItems.gun(Gun.CT2)).isItemEnabled(level().enabledFeatures());
        });
        d.run(() -> BarrelworksConfig.DISABLED_GUNS.set(List.of()));
    }

    // --- Aynı tezgâhta iki oyuncu

    private void two() throws Exception {
        d.run(() -> {
            for (Bot bot : List.of(a, b)) {
                clean(bot);
                bot.at(0, Y, 0);
                bot.player.getInventory().setItem(1, new ItemStack(ModItems.STEEL.get(), 6));
            }
        });
        d.check("iki oyuncu aynı tezgâhta kendi malzemesiyle üretir", () -> Workbench.craft(a.player, BENCH, "gun_barrel", 64) == 2 && Workbench.craft(b.player, BENCH, "gun_barrel", 64) == 2
                && all(ModItems.GUN_BARREL.get()) == 4 && all(ModItems.STEEL.get()) == 0);
        d.check("bütün tarifler malzemesiz reddedilir", () -> Bench.all().stream().allMatch(recipe -> Workbench.craft(a.player, BENCH, recipe.id(), 1) == 0));
        d.run(() -> {
            clean(a);
            b.at(0, Y, 6);
        });
    }

    // --- Taret: sahibi çevrimdışıyken, kırılınca

    private void turret() throws Exception {
        BlockPos at = new BlockPos(3, Y, 0);
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.TURRET.get()));
            a.use(at.below(), net.minecraft.core.Direction.UP);
            ((TurretEntity) level().getBlockEntity(at)).load(100);
            BarrelworksConfig.TURRET_PLAYERS.set(true);
            b.at(12, Y, 0);
            b.player.setHealth(20);
        });
        d.run(a::leave);
        d.ticks(60);
        d.check("sahibi oyunda yokken de taret yabancıya ateş eder", () -> ((TurretEntity) level().getBlockEntity(at)).rounds() < 100);
        d.run(() -> {
            BarrelworksConfig.TURRET_PLAYERS.set(false);
            b.at(0, Y, 6);
            if (b.player.isDeadOrDying()) {
                b.respawn();
                b.player.teleportTo(level(), 0.5, Y, 6.5, Set.of(), 0, 0, true);
            }
            a.join();
        });
        d.ticks(20);
        int left = d.get(() -> ((TurretEntity) level().getBlockEntity(at)).rounds());
        d.run(() -> {
            clean(a);
            level().destroyBlock(at, true);
        });
        d.check("kırılan taretin mermisi ve kendisi düşer: " + left, () -> all(ball()) == left && all(ModBlocks.TURRET.get().asItem()) == 1);
        d.run(() -> clean(a));
    }

    // --- Yazılar: ölüm, eşya, varlık, blok, etki

    private void texts() {
        Language words = Language.getInstance();
        BooleanSupplier deaths = () -> {
            boolean all = true;
            for (var entry : level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).listElements().toList()) {
                if (entry.key().identifier().getNamespace().equals("barrelworks")) {
                    String key = "death.attack." + entry.value().msgId();
                    if (!words.has(key) || !words.has(key + ".player")) {
                        d.note("ölüm yazısı eksik: " + key);
                        all = false;
                    }
                }
            }
            return all;
        };
        d.check("her hasar türünün ölüm yazısı var", deaths);
        d.check("her eşyanın adı var", () -> {
            boolean all = true;
            for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("barrelworks") && !words.has(item.getDescriptionId())) {
                    d.note("adı yok: " + item.getDescriptionId());
                    all = false;
                }
            }
            for (var type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
                if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals("barrelworks") && !words.has(type.getDescriptionId())) {
                    d.note("adı yok: " + type.getDescriptionId());
                    all = false;
                }
            }
            return all;
        });
        d.run(() -> BombEntity.toss(level(), a.player, Bomb.SMOKE));
        d.run(() -> level().getEntitiesOfClass(TargetDummyEntity.class, new AABB(BENCH).inflate(40)).forEach(TargetDummyEntity::discard));
    }
}
