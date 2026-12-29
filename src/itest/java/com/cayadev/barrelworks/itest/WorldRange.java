package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.RangeScore;
import com.cayadev.barrelworks.gun.ArmedPillagers;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.RangeTargetEntity;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.world.RangeBoardBlock;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;

/** Silahlı yağmacılar, karakol ganimeti, kapatılan silahlar ve atış poligonu. */
final class WorldRange {
    private final Driver d;
    private final Bot a;

    WorldRange(Driver d, Bot a) {
        this.d = d;
        this.a = a;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    void run() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("gamerule natural_health_regeneration false");
        d.console("difficulty normal");
        d.console("time set noon");
        d.run(() -> {
            GunRange.platform(level());
            a.join();
            a.player.setGameMode(GameType.CREATIVE);
            a.player.teleportTo(level(), 0.5, GunRange.Y, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(80);
        loot();
        ratio();
        fight();
        drops();
        closed();
        range();
        d.run(a::leave);
    }

    private List<ItemStack> chest() {
        LootTable table = d.server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("chests/pillager_outpost")));
        return table.getRandomItems(new LootParams.Builder(level()).withParameter(LootContextParams.ORIGIN, a.player.position()).create(LootContextParamSets.CHEST));
    }

    private static boolean ours(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("barrelworks");
    }

    private void loot() {
        int[] rounds = new int[1];
        int[] parts = new int[1];
        d.check("karakol sandığında mermi ve parça çıkar, silah çıkmaz", () -> {
            for (int i = 0; i < 200; i++) {
                for (ItemStack stack : chest()) {
                    String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                    if (GunItem.of(stack) != null) {
                        return false;
                    }
                    rounds[0] += ours(stack) && id.startsWith("ammo_") ? stack.getCount() : 0;
                    parts[0] += ours(stack) && List.of("steel", "gun_barrel", "gun_action", "ballistic_fabric").contains(id) ? stack.getCount() : 0;
                }
            }
            return rounds[0] > 200 * 10 && parts[0] > 200;
        });
        d.note("ölçüm karakol sandığı: sandık başına " + rounds[0] / 200 + " mermi, " + parts[0] / 200.0 + " parça");
        d.check("ganimet ayarı kapalıyken sandıkta moddan bir şey yok", () -> {
            BarrelworksConfig.LOOT.set(false);
            boolean none = true;
            for (int i = 0; i < 40; i++) {
                none &= chest().stream().noneMatch(WorldRange::ours);
            }
            BarrelworksConfig.LOOT.set(true);
            return none;
        });
    }

    private Pillager pillager(double x, double z, Gun gun) {
        Pillager pillager = EntityTypes.PILLAGER.create(level(), EntitySpawnReason.PATROL);
        pillager.setPos(x, GunRange.Y, z);
        pillager.finalizeSpawn(level(), level().getCurrentDifficultyAt(pillager.blockPosition()), EntitySpawnReason.PATROL, null);
        level().addFreshEntity(pillager);
        if (gun != null) {
            ArmedPillagers.arm(pillager, gun);
        }
        return pillager;
    }

    private void clear() {
        for (var entity : level().getEntities(a.player, new AABB(a.player.blockPosition()).inflate(80))) {
            entity.discard();
        }
    }

    private void ratio() {
        Map<Gun, Integer> seen = new EnumMap<>(Gun.class);
        int armed = d.get(() -> {
            int count = 0;
            for (int i = 0; i < 800; i++) {
                Pillager pillager = pillager(20, 0, null);
                Gun gun = GunItem.of(pillager.getMainHandItem());
                if (gun != null) {
                    count++;
                    seen.merge(gun, 1, Integer::sum);
                }
                pillager.discard();
            }
            return count;
        });
        d.check("yağmacıların dörtte biri silahlı doğar: 800'de " + armed + " " + seen, armed > 150 && armed < 250 && seen.keySet().equals(Set.of(Gun.NT9, Gun.HM9, Gun.PG12, Gun.KZ47)));
        d.check("oran sıfırken kimse silahlı doğmaz", () -> {
            BarrelworksConfig.ARMED_PILLAGERS.set(0.0);
            boolean none = true;
            for (int i = 0; i < 100; i++) {
                Pillager pillager = pillager(20, 0, null);
                none &= GunItem.of(pillager.getMainHandItem()) == null;
                pillager.discard();
            }
            BarrelworksConfig.ARMED_PILLAGERS.set(0.25);
            return none;
        });
    }

    /** Zırhsız, duran oyuncuya karşı her silahla: canı ne kadar sürede biter, tek isabet ne kadar vurur. */
    private void fight() throws Exception {
        for (Gun gun : List.of(Gun.NT9, Gun.HM9, Gun.PG12, Gun.KZ47)) {
            d.run(() -> {
                clear();
                a.player.setGameMode(GameType.SURVIVAL);
                a.player.setHealth(20);
                a.player.removeAllEffects();
                a.vulnerable();
                a.player.teleportTo(level(), 0.5, GunRange.Y, 0.5, Set.of(), -90, 0, true);
                BarrelworksConfig.BLEEDING.set(false);
                pillager(gun == Gun.PG12 ? 7.5 : 12.5, 0.5, gun).setTarget(a.player);
            });
            float biggest = 0;
            float health = 20;
            int first = -1;
            int time = 0;
            for (; time < 900; time++) {
                d.ticks(1);
                float now = d.get(() -> a.player.getHealth());
                if (now < health) {
                    first = first < 0 ? time : first;
                    biggest = Math.max(biggest, health - now);
                }
                health = now;
                if (now <= 0) {
                    break;
                }
            }
            d.note("ölçüm yağmacı " + gun.key() + ": ilk isabet " + first / 20.0 + " sn, ölüm " + (health <= 0 ? time / 20.0 + " sn" : "yok, kalan can " + health) + ", en büyük kayıp " + biggest);
            d.check(gun.key() + " taşıyan yağmacı oyuncuyu vurur ama tek seferde öldürmez", first >= 0 && biggest < 15 && (health > 0 || time - first >= 20));
            d.run(() -> {
                if (a.player.isDeadOrDying()) {
                    a.respawn();
                }
                a.player.setGameMode(GameType.CREATIVE);
                a.player.teleportTo(level(), 0.5, GunRange.Y, 0.5, Set.of(), -90, 0, true);
                BarrelworksConfig.BLEEDING.set(true);
            });
        }
        // Arkadaşını vurmaz, golemle savaşır.
        List<LivingEntity> scene = new ArrayList<>();
        d.run(() -> {
            clear();
            IronGolem golem = EntityTypes.IRON_GOLEM.create(level(), EntitySpawnReason.COMMAND);
            golem.setPos(4.5, GunRange.Y, 0.5);
            golem.setNoAi(true);
            level().addFreshEntity(golem);
            Pillager friend = pillager(8.5, 0.5, Gun.NT9);
            friend.setNoAi(true);
            Pillager shooter = pillager(13.5, 0.5, Gun.KZ47);
            shooter.setTarget(golem);
            scene.addAll(List.of(golem, friend, shooter));
        });
        d.ticks(200);
        d.check("yağmacının mermisi arkadaşından geçer, golemi vurur", () -> scene.get(1).getHealth() == scene.get(1).getMaxHealth() && scene.get(0).getHealth() < scene.get(0).getMaxHealth());
        d.run(this::clear);
    }

    private void drops() throws Exception {
        int[] rounds = new int[1];
        boolean[] gun = new boolean[1];
        d.run(() -> {
            for (int i = 0; i < 40; i++) {
                Pillager pillager = pillager(6.5, 0.5, Gun.KZ47);
                pillager.setNoAi(true);
                pillager.hurtServer(level(), level().damageSources().playerAttack(a.player), 1000);
            }
        });
        d.ticks(30);
        d.run(() -> {
            for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, new AABB(a.player.blockPosition()).inflate(20))) {
                rounds[0] += item.getItem().is(ModItems.ammo(com.cayadev.barrelworks.core.Ammo.WARSAW_762)) ? item.getItem().getCount() : 0;
                gun[0] |= GunItem.of(item.getItem()) != null;
            }
            clear();
        });
        d.check("silahlı yağmacı mermi düşürür, silahını düşürmez: 40 yağmacıdan " + rounds[0] + " mermi", rounds[0] >= 160 && rounds[0] <= 480 && !gun[0]);
    }

    private void closed() throws Exception {
        d.run(() -> {
            BarrelworksConfig.DISABLED_GUNS.set(List.of("tk4"));
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.TK4));
            Guns.get().shoot(a.player);
        });
        d.check("kapatılan silah ateş etmez", () -> GunItem.state(a.player.getMainHandItem()).totalRounds() == 31);
        d.check("kapatılan silah tezgâhta yapılmaz, ötekiler yapılır", () -> !Workbench.allowed(Bench.get("gun_tk4")) && Workbench.allowed(Bench.get("gun_kz47")));
        d.ticks(12);
        d.run(() -> {
            BarrelworksConfig.DISABLED_GUNS.set(List.of());
            a.player.setGameMode(GameType.SURVIVAL);
            Guns.get().shoot(a.player);
        });
        d.check("açılınca yeniden ateş eder", () -> GunItem.state(a.player.getMainHandItem()).totalRounds() == 30);
    }

    private void range() throws Exception {
        BlockPos at = new BlockPos(2, GunRange.Y, 0);
        d.run(() -> {
            clear();
            level().setBlockAndUpdate(at, ModBlocks.RANGE_BOARD.get().defaultBlockState().setValue(RangeBoardBlock.FACING, Direction.WEST));
            a.player.setGameMode(GameType.CREATIVE);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            a.player.teleportTo(level(), 0.5, GunRange.Y, 1.5, Set.of(), -90, 0, true);
            a.use(at, Direction.WEST);
        });
        d.check("panoya sağ tıklayınca süre başlar", () -> board(at).running());
        d.ticks(RangeScore.COUNTDOWN + 25);
        d.check("üç hedef çıkar, panonun arkasında ve 8-31 blok arasında", () -> board(at).targets().size() == RangeScore.TARGETS
                && board(at).targets().stream().allMatch(target -> target.getX() > 9.5 && target.getX() < 34));
        Set<Integer> hit = new HashSet<>();
        boolean moved = false;
        double before = d.get(() -> board(at).targets().stream().mapToDouble(LivingEntity::getZ).sum());
        d.run(() -> a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.DM14)));
        for (int i = 0; i < 40; i++) {
            d.ticks(14);
            moved |= d.get(() -> Math.abs(board(at).targets().stream().mapToDouble(LivingEntity::getZ).sum() - before) > 0.05);
            d.run(() -> {
                if (GunItem.state(a.player.getMainHandItem()).totalRounds() < 3) {
                    a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.DM14));
                }
                for (RangeTargetEntity target : board(at).targets()) {
                    if (!target.isRemoved() && target.sinceHit(0) < 0 && hit.add(target.getId())) {
                        a.player.lookAt(EntityAnchorArgument.Anchor.EYES, target.position().add(0, 1.62, 0));
                        Guns.get().setAds(a.player, true);
                        Guns.get().shoot(a.player);
                        return;
                    }
                }
            });
        }
        int points = d.get(() -> board(at).points());
        d.check("hedefler iki yana gider gelir", moved);
        d.check("vurulan hedefler puan yazdırır: " + hit.size() + " atış, " + points + " puan", points > 100);
        d.ticks(RangeScore.LENGTH - 40 * 14 + 40);
        d.check("altmış saniye sonra biter, sonuç panoya yazılır, hedefler kalkar", () -> !board(at).running() && board(at).best().size() == 1 && board(at).best().get(0).points() == points
                && level().getEntitiesOfClass(RangeTargetEntity.class, new AABB(at).inflate(60)).isEmpty());
        d.check("sonuç dünyayla kaydedilir", () -> {
            var tag = board(at).saveWithFullMetadata(level().registryAccess());
            return tag.getIntOr("count", 0) == 1 && tag.getStringOr("name0", "").equals(a.name);
        });
        d.run(() -> level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()));
    }

    private RangeBoardEntity board(BlockPos at) {
        return (RangeBoardEntity) level().getBlockEntity(at);
    }
}
