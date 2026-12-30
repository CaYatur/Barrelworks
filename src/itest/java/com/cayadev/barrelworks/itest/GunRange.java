package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.BallisticSet;
import com.cayadev.barrelworks.core.BulletArmor;
import com.cayadev.barrelworks.core.Cover;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.core.FireMode;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.RocketEntity;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import com.cayadev.barrelworks.item.ModItems;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Silahların sunucudaki davranışı: hasar tablosu, zırh, yıpranma, doldurma, duvar ve cam, canlılar, roket, kukla. */
final class GunRange {
    /** Deneme alanı yerin üstünde taş bir düzlük. */
    static final int Y = 150;
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private record Kit(String name, DamageTable.Set set, List<Item> items) {
    }

    private static final List<Kit> KITS = List.of(
            new Kit("zırhsız", DamageTable.Set.NONE, List.of(Items.AIR, Items.AIR, Items.AIR, Items.AIR)),
            new Kit("demir", DamageTable.Set.IRON, List.of(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS)),
            new Kit("elmas", DamageTable.Set.DIAMOND, List.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS)),
            new Kit("netherit", DamageTable.Set.NETHERITE, List.of(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS)),
            new Kit("balistik 1", DamageTable.Set.BALLISTIC_1, ballistic(BallisticSet.ONE)),
            new Kit("balistik 2", DamageTable.Set.BALLISTIC_2, ballistic(BallisticSet.TWO)),
            new Kit("balistik 3", DamageTable.Set.BALLISTIC_3, ballistic(BallisticSet.THREE)));

    static List<Item> ballistic(BallisticSet set) {
        return java.util.Arrays.stream(BallisticSet.Piece.values()).map(piece -> ModItems.armor(set, piece)).toList();
    }

    private final Driver d;
    private final Bot a;
    private final Bot b;

    GunRange(Driver d, Bot a, Bot b) {
        this.d = d;
        this.a = a;
        this.b = b;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    static void platform(ServerLevel level) {
        for (int x = -8; x <= 48; x++) {
            for (int z = -8; z <= 8; z++) {
                level.setBlockAndUpdate(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState());
                for (int y = 0; y < 5; y++) {
                    level.setBlockAndUpdate(new BlockPos(x, Y + y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    void run() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("gamerule natural_health_regeneration false");
        d.console("time set noon");
        d.run(() -> {
            platform(level());
            a.join();
            b.join();
            for (Bot bot : List.of(a, b)) {
                bot.player.setGameMode(GameType.SURVIVAL);
                bot.player.teleportTo(level(), 0.5, Y, 0.5, java.util.Set.of(), 0, 0, true);
            }
        });
        d.ticks(80);
        damageTable();
        wear();
        reloads();
        rate();
        walls();
        aiming();
        creatures();
        teams();
        dummy();
        rocket();
        closedWorld();
        d.run(() -> {
            a.leave();
            b.leave();
        });
    }

    private void gun(Bot bot, Gun gun) {
        bot.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(gun));
    }

    private void face(Bot from, Vec3 at) {
        from.player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
    }

    /** Oyuncuyu eldeki silahın atış aralığı dolunca bir kez ateş ettirir. */
    private <T> T shot(Bot from, Supplier<Vec3> at, Supplier<T> after) throws Exception {
        Gun gun = d.get(() -> GunItem.of(from.player.getMainHandItem()));
        d.ticks((int) Math.ceil(gun.ticksPerShot()) + 4);
        return d.get(() -> {
            face(from, at.get());
            Guns.get().shoot(from.player);
            return after.get();
        });
    }

    private static Vec3 zone(LivingEntity target, HitZone zone) {
        double part = switch (zone) {
            case HEAD -> 0.88;
            case BODY -> 0.55;
            // Sapma en çok olduğunda da gövdeye taşmayacak kadar aşağı.
            case LIMB -> 0.08;
        };
        return new Vec3(target.getX(), target.getY(part), target.getZ());
    }

    private void full(LivingEntity target) {
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400);
        target.setHealth(400);
        target.removeAllEffects();
    }

    private void dress(Bot bot, List<Item> items) {
        for (int i = 0; i < 4; i++) {
            bot.player.setItemSlot(SLOTS.get(i), new ItemStack(items.get(i)));
        }
    }

    /** Her silah, her set, her bölge: giden can ekrandaki sayıyla aynı olmalı. */
    private void damageTable() throws Exception {
        d.run(() -> {
            a.at(0, Y, 0);
            b.at(2, Y, 0);
            Guns.get().setAds(a.player, true);
        });
        for (Gun gun : Gun.values()) {
            if (gun.isLauncher()) {
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (Kit kit : KITS) {
                for (HitZone zone : HitZone.values()) {
                    d.run(() -> {
                        gun(a, gun);
                        dress(b, kit.items());
                        full(b.player);
                    });
                    float lost = shot(a, () -> zone(b.player, zone), () -> 400 - b.player.getHealth());
                    double expected = DamageTable.shot(gun, 2, zone) * BulletArmor.passes(kit.set().protection(), gun.ammo().penetration());
                    // Pompalının saçmaları komşu bölgeye taşabilir; yalnız gövdede tam sayı beklenir.
                    double slack = gun.pellets() > 1 && zone != HitZone.BODY ? expected * 0.45 : 0.06;
                    if (Math.abs(lost - expected) > slack) {
                        d.check(gun + " " + kit.name() + " " + zone + ": beklenen " + expected + ", giden " + lost, false);
                    }
                    if (zone == HitZone.BODY) {
                        line.append(' ').append((int) Math.ceil(20 / lost - 1e-4));
                    }
                }
            }
            d.note(gun.key() + " gövdeden öldüren atış (zırhsız, demir, elmas, netherit, balistik 1-2-3):" + line);
            String table = " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0) + " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0.18)
                    + " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0.30) + " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0.36)
                    + " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0.50) + " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0.60) + " " + DamageTable.shotsToKill(gun, 2, HitZone.BODY, 0.70);
            d.check(gun.key() + " gerçek oyuncuyu tablodaki sayıda atışla öldürür:" + table, line.toString().equals(table));
        }
        // Uzaktan: hasar düşer
        d.run(() -> {
            gun(a, Gun.NT9);
            dress(b, KITS.get(0).items());
            b.at(40, Y, 0);
            full(b.player);
        });
        d.ticks(20);
        float far = shot(a, () -> zone(b.player, HitZone.BODY).add(0, 0.15, 0), () -> 400 - b.player.getHealth());
        d.note("NT-9 40 bloktan " + far);
        d.check("uzaktan hasar en aza iner", Math.abs(far - 3.8) < 0.06);
        d.run(() -> {
            b.at(2, Y, 0);
            dress(b, KITS.get(3).items());
            var enchantments = level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            b.player.getItemBySlot(EquipmentSlot.CHEST).enchant(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION), 4);
            gun(a, Gun.TK4);
            full(b.player);
        });
        d.ticks(20);
        float enchanted = shot(a, () -> zone(b.player, HitZone.BODY), () -> 400 - b.player.getHealth());
        d.check("Koruma IV netherit göğüslüğe 8 puan ekler: " + enchanted, Math.abs(enchanted - 8.5 * BulletArmor.passes(0.44, 0.10)) < 0.06);
        // Gerçekten öldürür
        d.run(() -> {
            dress(b, KITS.get(0).items());
            gun(a, Gun.KX338);
            b.player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20);
            b.player.setHealth(20);
        });
        boolean dead = shot(a, () -> zone(b.player, HitZone.BODY), () -> b.player.isDeadOrDying());
        d.check("KX-338 tek atışta öldürür", dead);
        d.check("ölüm yazısı çıkar", () -> a.said.stream().anyMatch(text -> text.contains("barrelworks.bullet")));
        d.run(b::respawn);
        d.ticks(5);
        d.run(() -> {
            b.player.teleportTo(level(), 2.5, Y, 0.5, java.util.Set.of(), 0, 0, true);
            full(b.player);
        });
        d.ticks(70);
    }

    /** Durmadan mermi yiyen zırh on saniyede bir kez, yüzde bir yıpranır. */
    private void wear() throws Exception {
        d.run(() -> {
            gun(a, Gun.TK4);
            dress(b, KITS.get(2).items());
            full(b.player);
            b.vulnerable();
        });
        // Önceki denemede vurulan parçanın on saniyesi dolsun.
        d.ticks(BulletArmor.WEAR_EVERY);
        for (int i = 0; i < 10; i++) {
            shot(a, () -> zone(b.player, HitZone.BODY), () -> null);
        }
        ItemStack chest = d.get(() -> b.player.getItemBySlot(EquipmentSlot.CHEST));
        d.note("10 mermiden sonra göğüslükte yıpranma " + chest.getDamageValue() + " / " + chest.getMaxDamage());
        d.check("10 mermi göğüslüğü bir kez yıpratır", chest.getDamageValue() == BulletArmor.wear(chest.getMaxDamage()));
        d.check("vurulmayan parçalar yıpranmaz", () -> b.player.getItemBySlot(EquipmentSlot.HEAD).getDamageValue() == 0 && b.player.getItemBySlot(EquipmentSlot.LEGS).getDamageValue() == 0);
        d.ticks(BulletArmor.WEAR_EVERY);
        shot(a, () -> zone(b.player, HitZone.BODY), () -> null);
        d.check("on saniye sonra bir kez daha yıpranır", () -> chest.getDamageValue() == 2 * BulletArmor.wear(chest.getMaxDamage()));
        d.run(() -> dress(b, KITS.get(0).items()));
    }

    private int count(Ammo ammo) {
        return a.player.getInventory().countItem(ModItems.ammo(ammo));
    }

    private void loaded(Gun gun, int rounds, boolean chambered) {
        gun(a, gun);
        GunItem.setState(a.player.getMainHandItem(), GunItem.state(a.player.getMainHandItem()).withAmmo(rounds, chambered));
    }

    private int rounds() {
        return GunItem.loaded(a.player.getMainHandItem());
    }

    private void reloads() throws Exception {
        d.ticks(50);
        d.run(() -> {
            a.player.getInventory().clearContent();
            loaded(Gun.NT9, 0, false);
            Guns.get().reload(a.player);
        });
        d.ticks(50);
        d.check("mermisi olmayan dolduramaz", () -> rounds() == 0);
        d.run(() -> {
            a.player.getInventory().setItem(10, new ItemStack(ModItems.ammo(Ammo.NINE_MM), 10));
            a.player.getInventory().setItem(11, new ItemStack(ModItems.ammo(Ammo.NATO_556), 20));
            Guns.get().reload(a.player);
        });
        d.ticks(10);
        d.check("doldurma bitmeden mermi harcanmaz", () -> rounds() == 0 && count(Ammo.NINE_MM) == 10);
        d.ticks(45);
        d.check("on mermi yarım şarjör doldurur", () -> rounds() == 10 && count(Ammo.NINE_MM) == 0 && count(Ammo.NATO_556) == 20);
        d.run(() -> {
            a.player.getInventory().setItem(10, new ItemStack(ModItems.ammo(Ammo.NINE_MM), 64));
            Guns.get().reload(a.player);
        });
        d.ticks(50);
        d.check("dolu silah namludakiyle 16 mermi alır, yalnız eksik harcanır", () -> rounds() == 16 && count(Ammo.NINE_MM) == 58);
        d.run(() -> {
            loaded(Gun.PG12, 1, false);
            a.player.getInventory().setItem(12, new ItemStack(ModItems.ammo(Ammo.SHELL), 3));
            Guns.get().reload(a.player);
        });
        d.waitFor("üç fişek", 80, () -> rounds() == 4 && count(Ammo.SHELL) == 0);
        d.check("pompalı fişek fişek dolar", true);
        d.run(() -> {
            a.player.getInventory().setItem(12, new ItemStack(ModItems.ammo(Ammo.SHELL), 5));
            loaded(Gun.PG12, 0, false);
            Guns.get().reload(a.player);
        });
        d.waitFor("iki fişek", 80, () -> rounds() == 2);
        d.run(() -> {
            face(a, new Vec3(-7, Y + 1, 0));
            Guns.get().shoot(a.player);
        });
        d.ticks(30);
        d.check("ateş doldurmayı keser, takılan fişek durur", () -> rounds() == 1 && count(Ammo.SHELL) == 3);
        d.run(() -> {
            loaded(Gun.RK7, 0, false);
            a.player.getInventory().setItem(13, new ItemStack(ModItems.ammo(Ammo.ROCKET), 2));
            Guns.get().reload(a.player);
        });
        d.ticks(70);
        d.check("roketatar bir roket alır", () -> rounds() == 1 && count(Ammo.ROCKET) == 1);
        // Doldururken silahı değiştiren mermi kaybetmez
        d.run(() -> {
            loaded(Gun.TK4, 0, false);
            Guns.get().reload(a.player);
        });
        d.ticks(10);
        d.run(() -> a.player.getInventory().setSelectedSlot(3));
        d.ticks(60);
        d.check("yarım kalan doldurma mermi yakmaz", () -> count(Ammo.NATO_556) == 20);
        d.run(() -> {
            a.player.getInventory().setSelectedSlot(0);
            a.player.setGameMode(GameType.CREATIVE);
            loaded(Gun.TK4, 0, false);
            Guns.get().reload(a.player);
        });
        d.ticks(60);
        d.check("yaratıcı modda mermi harcanmaz", () -> rounds() == 30 && count(Ammo.NATO_556) == 20);
        d.run(() -> {
            Guns.get().refit(a.player, 1, 1);
            Guns.get().refit(a.player, 2, 1);
        });
        d.check("yaratıcı modda eklenti takılır", () -> GunItem.state(a.player.getMainHandItem()).suppressed() && GunItem.state(a.player.getMainHandItem()).effectiveClip(Gun.TK4) == 42);
        d.run(() -> {
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.getInventory().clearContent();
        });
    }

    private void rate() throws Exception {
        for (Gun gun : List.of(Gun.TK4, Gun.VX45, Gun.LT60)) {
            d.ticks(20);
            int before = d.get(() -> {
                gun(a, gun);
                face(a, new Vec3(-7, Y + 3, 0));
                return rounds();
            });
            for (int i = 0; i < 20; i++) {
                d.run(() -> {
                    Guns.get().shoot(a.player);
                    Guns.get().shoot(a.player);
                });
                d.ticks(1);
            }
            int fired = before - d.get(this::rounds);
            d.note(gun.key() + " 20 tickte " + fired + " mermi attı, beklenen " + gun.rpm() / 60.0);
            d.check(gun.key() + " kendi hızında atar", Math.abs(fired - gun.rpm() / 60.0) <= 3);
        }
        d.ticks(30);
        d.run(() -> {
            gun(a, Gun.HM9);
            GunItem.setState(a.player.getMainHandItem(), GunItem.state(a.player.getMainHandItem()).withFireMode(FireMode.BURST));
            Guns.get().shoot(a.player);
        });
        d.ticks(12);
        d.check("seri mod tek basışta üç mermi atar", () -> rounds() == 28);
    }

    private void wall(net.minecraft.world.level.block.Block block) {
        for (int y = 0; y < 3; y++) {
            for (int z = -1; z <= 1; z++) {
                level().setBlockAndUpdate(new BlockPos(4, Y + y, z), block.defaultBlockState());
            }
        }
    }

    private void walls() throws Exception {
        d.run(() -> {
            gun(a, Gun.TK4);
            b.at(8, Y, 0);
            full(b.player);
            wall(Blocks.STONE);
        });
        d.ticks(20);
        float stone = shot(a, () -> zone(b.player, HitZone.BODY), () -> 400 - b.player.getHealth());
        d.check("taş mermiyi durdurur ve kırılmaz", stone == 0 && d.get(() -> level().getBlockState(new BlockPos(4, Y + 1, 0)).is(Blocks.STONE)));
        d.run(() -> wall(Blocks.GLASS));
        float glass = shot(a, () -> zone(b.player, HitZone.BODY), () -> 400 - b.player.getHealth());
        d.check("cam kırılır", () -> level().getBlockState(new BlockPos(4, Y + 1, 0)).isAir());
        d.check("camı kıran mermi zayıflamaz: " + glass, Math.abs(glass - 8.5) < 0.06);
        d.run(() -> {
            full(b.player);
            wall(Blocks.GLASS);
            BarrelworksConfig.BREAK_GLASS.set(false);
        });
        float kept = shot(a, () -> zone(b.player, HitZone.BODY), () -> 400 - b.player.getHealth());
        d.check("ayar kapalıyken cam kırılmaz", kept == 0 && d.get(() -> level().getBlockState(new BlockPos(4, Y + 1, 0)).is(Blocks.GLASS)));
        d.run(() -> {
            BarrelworksConfig.BREAK_GLASS.set(true);
            a.player.setGameMode(GameType.ADVENTURE);
        });
        shot(a, () -> zone(b.player, HitZone.BODY), () -> null);
        d.check("macera modunda cam kırılmaz", () -> level().getBlockState(new BlockPos(4, Y + 1, 0)).is(Blocks.GLASS));
        d.run(() -> {
            a.player.setGameMode(GameType.SURVIVAL);
        });
        // Siper: ağaç zayıflatır, iki kat ağaç ve taş durdurur
        cover(Gun.TK4, Blocks.OAK_LEAVES, Cover.LEAVES);
        cover(Gun.TK4, Blocks.OAK_PLANKS, Cover.WOOD);
        cover(Gun.NT9, Blocks.OAK_PLANKS, Cover.WOOD);
        cover(Gun.KX338, Blocks.OAK_LOG, Cover.WOOD);
        cover(Gun.KZ47, wool(), Cover.CLOTH);
        cover(Gun.TK4, Blocks.DIRT, Cover.HARD);
        cover(Gun.KX338, Blocks.IRON_BLOCK, Cover.HARD);
        d.run(() -> BarrelworksConfig.PIERCE_BLOCKS.set(false));
        cover(Gun.TK4, Blocks.OAK_PLANKS, Cover.HARD);
        d.run(() -> BarrelworksConfig.PIERCE_BLOCKS.set(true));
        d.run(() -> wall(Blocks.AIR));
    }

    private static net.minecraft.world.level.block.Block wool() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("white_wool"));
    }

    /** Tek blokluk duvarın arkasına geçen hasar. Mermi eğik girdiği için kalınlık bir bloktan biraz fazladır. */
    private void cover(Gun gun, net.minecraft.world.level.block.Block block, Cover kind) throws Exception {
        d.run(() -> {
            gun(a, gun);
            wall(block);
            full(b.player);
        });
        double[] seen = shot(a, () -> zone(b.player, HitZone.BODY), () -> new double[] {400 - b.player.getHealth(), 1 / Math.abs(a.player.getLookAngle().x)});
        double expected = gun.damage(8) * Cover.left(gun.ammo().power(), kind.cost(seen[1]));
        d.check("siper " + gun.key() + " " + block + ": geçen " + seen[0] + ", beklenen " + expected, Math.abs(seen[0] - expected) < 0.25);
        d.check("siper bloğu kırılmaz: " + block, () -> level().getBlockState(new BlockPos(4, Y + 1, 0)).is(block));
    }

    private void aiming() throws Exception {
        d.run(() -> Guns.get().setAds(a.player, false));
        d.ticks(3);
        double free = d.get(() -> a.player.getAttributeValue(Attributes.MOVEMENT_SPEED));
        d.run(() -> Guns.get().setAds(a.player, true));
        d.ticks(3);
        double aimed = d.get(() -> a.player.getAttributeValue(Attributes.MOVEMENT_SPEED));
        d.run(() -> a.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
        d.ticks(3);
        double after = d.get(() -> a.player.getAttributeValue(Attributes.MOVEMENT_SPEED));
        d.check("nişan yavaşlatır, silah bırakılınca hız döner: " + free + " " + aimed + " " + after, Math.abs(aimed - free * 0.78) < 1e-6 && after == free);
    }

    private <T extends Mob> T spawn(net.minecraft.world.entity.EntityType<T> type, double x) {
        T mob = type.create(level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        mob.setPos(x + 0.5, Y, 0.5);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        level().addFreshEntity(mob);
        return mob;
    }

    private void creatures() throws Exception {
        d.run(() -> {
            gun(a, Gun.TK4);
            b.at(2, Y, 7);
        });
        Mob enderman = d.get(() -> spawn(EntityTypes.ENDERMAN, 6));
        d.ticks(5);
        double[] seen = shot(a, () -> zone(enderman, HitZone.BODY), () -> new double[] {40 - enderman.getHealth(), enderman.getX()});
        d.check("enderman vurulur ve kaçmadan yer: " + seen[0], Math.abs(seen[0] - 8.5) < 0.06);
        d.run(enderman::discard);
        Mob zombie = d.get(() -> spawn(EntityTypes.ZOMBIE, 6));
        int shots = 0;
        while (shots < 10 && d.get(zombie::isAlive)) {
            shot(a, () -> zone(zombie, HitZone.BODY), () -> null);
            shots++;
        }
        d.check("TK-4 zombiyi üç gövde atışıyla öldürür: " + shots, shots == 3);
        Mob cow = d.get(() -> spawn(EntityTypes.COW, 6));
        float calf = shot(a, () -> zone(cow, HitZone.HEAD), () -> 10 - cow.getHealth());
        d.check("dört ayaklının kafa bölgesi yoktur: " + calf, Math.abs(calf - 8.5) < 0.06);
        d.run(cow::discard);
        for (var type : List.of(EntityTypes.WARDEN, EntityTypes.WITHER)) {
            Mob boss = d.get(() -> spawn(type, 7));
            d.ticks(5);
            float before = d.get(boss::getHealth);
            float lost = shot(a, () -> zone(boss, HitZone.BODY), () -> before - boss.getHealth());
            d.check("bossa hasarın yüzde 35'i işler: " + boss.getName().getString() + " " + lost, Math.abs(lost - 8.5 * 0.35) < 0.06);
            d.run(boss::discard);
        }
        EnderDragon dragon = d.get(() -> {
            EnderDragon made = EntityTypes.ENDER_DRAGON.create(level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            made.setPos(20, Y + 4, 0.5);
            level().addFreshEntity(made);
            return made;
        });
        d.ticks(5);
        float whole = d.get(dragon::getHealth);
        float bite = shot(a, () -> dragon.getSubEntities()[2].getBoundingBox().getCenter(), () -> whole - dragon.getHealth());
        d.note("ejderhanın gövdesinden giden " + bite);
        d.check("ejderha mermiden etkilenir", bite > 0);
        d.run(dragon::discard);
        d.ticks(5);
    }

    private void teams() throws Exception {
        d.console("team add deneme");
        d.console("team modify deneme friendlyFire false");
        d.console("team join deneme " + a.name);
        d.console("team join deneme " + b.name);
        Mob zombie = d.get(() -> {
            b.at(4, Y, 0);
            full(b.player);
            return spawn(EntityTypes.HUSK, 7);
        });
        d.ticks(20);
        float[] lost = shot(a, () -> zone(zombie, HitZone.BODY), () -> new float[] {400 - b.player.getHealth(), 20 - zombie.getHealth()});
        d.check("takım arkadaşı vurulmaz, mermi içinden geçer: " + lost[0] + ", " + lost[1], lost[0] == 0 && lost[1] > 8);
        d.run(zombie::discard);
        d.console("team remove deneme");
    }

    private void dummy() throws Exception {
        TargetDummyEntity dummy = d.get(() -> {
            b.at(2, Y, 7);
            TargetDummyEntity made = new TargetDummyEntity(ModEntities.TARGET_DUMMY.get(), level());
            made.setPos(4.5, Y, 0.5);
            level().addFreshEntity(made);
            return made;
        });
        float bare = shot(a, () -> zone(dummy, HitZone.HEAD), dummy::total);
        d.check("kukla kafa hasarını yazar: " + bare, Math.abs(bare - 8.5 * 2.5) < 0.06);
        d.ticks(70);
        d.run(() -> dummy.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE)));
        float worn = shot(a, () -> zone(dummy, HitZone.BODY), dummy::total);
        d.note("zırhlı kukla: " + worn + ", " + d.get(() -> dummy.getCustomName().getString()));
        d.check("kukla giydiği zırhı hesaba katar", Math.abs(worn - 8.5 * BulletArmor.passes(0.36, 0.10)) < 0.06);
        d.run(() -> {
            a.at(3, Y, 0);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            a.player.setShiftKeyDown(true);
            a.player.attack(dummy);
            a.player.setShiftKeyDown(false);
        });
        d.ticks(2);
        d.check("eğilip vurunca kukla ve zırhı yere düşer", () -> dummy.isRemoved() && dropped(ModItems.TARGET_DUMMY.get()) && dropped(Items.NETHERITE_CHESTPLATE));
        d.run(() -> level().getEntitiesOfClass(ItemEntity.class, new AABB(new BlockPos(4, Y, 0)).inflate(30)).forEach(Entity::discard));
    }

    private boolean dropped(Item item) {
        return !level().getEntitiesOfClass(ItemEntity.class, new AABB(new BlockPos(4, Y, 0)).inflate(8), entity -> entity.getItem().is(item)).isEmpty()
                || a.player.getInventory().countItem(item) > 0;
    }

    private void rocket() throws Exception {
        for (boolean breaks : new boolean[] {false, true}) {
            d.run(() -> {
                BarrelworksConfig.ROCKET_BREAKS_BLOCKS.set(breaks);
                a.at(-6, Y, 0);
                b.at(20, Y, 0);
                full(b.player);
                gun(a, Gun.RK7);
            });
            d.ticks(65);
            shot(a, () -> zone(b.player, HitZone.BODY), () -> null);
            d.ticks(25);
            float lost = d.get(() -> 400 - b.player.getHealth());
            long holes = d.get(() -> BlockPos.betweenClosedStream(16, Y - 1, -4, 24, Y - 1, 4).filter(pos -> level().getBlockState(pos).isAir()).count());
            d.check("roket tam isabette 30 can götürür: " + lost, lost > 24 && lost <= 30.01);
            d.check("roketin blok kırması ayara bağlıdır: " + holes + " delik", breaks == holes > 0);
            d.run(() -> {
                platform(level());
                b.at(20, Y, 0);
            });
        }
        d.run(() -> {
            full(b.player);
            RocketEntity.spawn(level(), a.player, Gun.RK7).discard();
        });
    }

    /** Kapalı dünyada silah susar. */
    private void closedWorld() throws Exception {
        d.run(() -> {
            BarrelworksConfig.DISABLED_DIMENSIONS.set(List.of("minecraft:overworld"));
            gun(a, Gun.NT9);
        });
        d.ticks(20);
        d.run(() -> Guns.get().shoot(a.player));
        d.check("kapalı dünyada ateş etmez", () -> rounds() == 16);
        d.run(() -> BarrelworksConfig.DISABLED_DIMENSIONS.set(List.of("kulesavasi:arena")));
        d.ticks(3);
        d.run(() -> Guns.get().shoot(a.player));
        d.check("açılınca yine ateş eder", () -> rounds() == 15);
    }
}
