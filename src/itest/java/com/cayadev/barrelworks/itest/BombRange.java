package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Turret;
import com.cayadev.barrelworks.effect.ModEffects;
import com.cayadev.barrelworks.gun.ArmedPillagers;
import com.cayadev.barrelworks.gun.BombEntity;
import com.cayadev.barrelworks.gun.Smoke;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.net.CombatEventPayload;
import com.cayadev.barrelworks.world.TurretEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dört bomba ve nöbetçi taret. */
final class BombRange {
    private static final int Y = GunRange.Y;
    private final Driver d;
    private final Bot a;
    private final Bot b;

    BombRange(Driver d, Bot a, Bot b) {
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
        d.console("difficulty normal");
        d.console("time set midnight");
        d.run(() -> {
            GunRange.platform(level());
            for (Bot bot : List.of(a, b)) {
                bot.join();
                bot.player.setGameMode(GameType.SURVIVAL);
            }
            stand(a, 0.5, 0.5, -90);
            stand(b, 0.5, 6.5, -90);
        });
        d.ticks(80);
        throwing();
        frag();
        flash();
        smoke();
        molotov();
        turret();
        d.run(() -> {
            a.leave();
            b.leave();
        });
    }

    private void stand(Bot bot, double x, double z, float yaw) {
        bot.player.teleportTo(level(), x, Y, z, Set.of(), yaw, 0, true);
        bot.player.setHealth(20);
        bot.player.removeAllEffects();
        bot.player.clearFire();
        bot.vulnerable();
    }

    private void clear() {
        for (var entity : level().getEntities(a.player, new AABB(a.player.blockPosition()).inflate(80))) {
            if (entity != b.player) {
                entity.discard();
            }
        }
    }

    private Mob spawn(EntityType<? extends Mob> type, double x, double z) {
        Mob mob = type.create(level(), EntitySpawnReason.COMMAND);
        mob.setPos(x, Y, z);
        mob.setNoAi(true);
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        level().addFreshEntity(mob);
        return mob;
    }

    /** Verilen yerde duran, süresi yeni başlamış bomba. */
    private void drop(Bomb bomb, double x, double y, double z) {
        BombEntity entity = BombEntity.toss(level(), a.player, bomb);
        entity.setPos(x, y, z);
        entity.setDeltaMovement(Vec3.ZERO);
    }

    private void throwing() throws Exception {
        d.run(() -> {
            clear();
            a.player.getInventory().clearContent();
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.bomb(Bomb.SMOKE), 3));
            a.player.gameMode.useItem(a.player, level(), a.player.getMainHandItem(), InteractionHand.MAIN_HAND);
            a.player.gameMode.useItem(a.player, level(), a.player.getMainHandItem(), InteractionHand.MAIN_HAND);
        });
        d.check("atılan bomba elden bir tane eksiltir, bekleme süresinde ikincisi atılmaz", () -> a.player.getMainHandItem().getCount() == 2
                && level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(40)).size() == 1);
        d.ticks(30);
        double far = d.get(() -> level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(60)).get(0).getX());
        d.run(this::clear);
        d.ticks(25);
        d.run(() -> {
            a.player.setShiftKeyDown(true);
            a.player.gameMode.useItem(a.player, level(), a.player.getMainHandItem(), InteractionHand.MAIN_HAND);
            a.player.setShiftKeyDown(false);
        });
        d.ticks(30);
        double near = d.get(() -> level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(60)).get(0).getX());
        d.check("düz atış uzağa, eğilerek atış yakına gider: " + far + " ve " + near, far > 10 && far < 34 && near < far * 0.7);
        d.run(this::clear);
        d.run(() -> BarrelworksConfig.BOMBS.set(false));
        d.ticks(25);
        d.run(() -> a.player.gameMode.useItem(a.player, level(), a.player.getMainHandItem(), InteractionHand.MAIN_HAND));
        d.check("ayar kapalıyken bomba atılmaz", () -> level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(40)).isEmpty());
        d.run(() -> BarrelworksConfig.BOMBS.set(true));
    }

    private void frag() throws Exception {
        List<Mob> cows = new ArrayList<>();
        d.run(() -> {
            clear();
            // İnek on canlıdır; zırhsız sayıları okumak için canı artırılmış zombi yerine demir golem kullanılır.
            for (double x : new double[] {17, 20, 23, 30}) {
                Mob golem = spawn(EntityTypes.IRON_GOLEM, x, 0.5);
                golem.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                cows.add(golem);
            }
            Mob hidden = spawn(EntityTypes.IRON_GOLEM, 15.5, 5.5);
            hidden.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            cows.add(hidden);
            for (int x = 11; x < 20; x++) {
                for (int y = 0; y < 4; y++) {
                    level().setBlockAndUpdate(new BlockPos(x, Y + y, 3), Blocks.STONE.defaultBlockState());
                }
            }
            drop(Bomb.FRAG, 15.5, Y, 0.5);
        });
        d.ticks(45);
        d.check("parça bombası süresinden önce patlamaz", () -> cows.get(0).getHealth() == cows.get(0).getMaxHealth());
        d.ticks(12);
        List<Float> lost = d.get(() -> cows.stream().map(cow -> cow.getMaxHealth() - cow.getHealth()).toList());
        d.note("ölçüm parça bombası, 1 4 7 14 blok ve duvar arkası: " + lost);
        d.check("parça bombası uzaklaştıkça az vurur, sekiz bloktan sonra vurmaz", lost.get(0) > lost.get(1) && lost.get(1) > lost.get(2) && lost.get(2) > 0 && lost.get(3) == 0);
        d.check("duvarın arkasındaki korunur", lost.get(4) == 0);
        d.check("parça bombası baştan blok kırmaz", () -> !level().getBlockState(new BlockPos(15, Y - 1, 0)).isAir() && !level().getBlockState(new BlockPos(15, Y + 1, 3)).isAir());
        d.run(() -> {
            clear();
            BarrelworksConfig.GRENADES_BREAK_BLOCKS.set(true);
            drop(Bomb.FRAG, 15.5, Y, 1.5);
        });
        d.ticks(60);
        d.check("ayarı açılınca blok kırar", () -> level().getBlockState(new BlockPos(15, Y, 3)).isAir() || level().getBlockState(new BlockPos(15, Y - 1, 1)).isAir());
        d.run(() -> {
            BarrelworksConfig.GRENADES_BREAK_BLOCKS.set(false);
            GunRange.platform(level());
            clear();
            stand(b, 15.5, 0.5, 90);
            drop(Bomb.FRAG, 13.5, Y, 0.5);
        });
        d.ticks(55);
        d.check("iki blok yanında patlayan bomba zırhsız oyuncuyu öldürür", () -> b.player.isDeadOrDying());
        d.run(() -> {
            b.respawn();
            b.player.setGameMode(GameType.SURVIVAL);
            stand(b, 18.5, 0.5, 90);
            drop(Bomb.FRAG, 13.5, Y, 0.5);
        });
        d.ticks(55);
        d.check("dört buçuk blokta yaralar ve kanatır: " + d.get(() -> b.player.getHealth()), () -> b.player.isAlive() && b.player.getHealth() < 12 && b.player.hasEffect(ModEffects.BLEEDING));
    }

    /** Oyuncuya giden son sersemletme gücü; gitmediyse 0. */
    private double flashed(Bot bot) {
        double power = 0;
        for (var packet : bot.heard) {
            if (packet instanceof ClientboundCustomPayloadPacket custom && custom.payload() instanceof CombatEventPayload event && event.kind() == CombatEventPayload.KIND_FLASH) {
                power = event.realA();
            }
        }
        return power;
    }

    private void flash() throws Exception {
        List<Mob> mobs = new ArrayList<>();
        d.run(() -> {
            clear();
            stand(a, 4.5, 0.5, -90);
            stand(b, 4.5, 2.5, 90);
            a.heard.clear();
            b.heard.clear();
            Mob zombie = spawn(EntityTypes.ZOMBIE, 12.5, -3.5);
            zombie.setNoAi(false);
            zombie.setTarget(a.player);
            mobs.add(zombie);
            drop(Bomb.FLASH, 10.5, Y + 0.2, 0.5);
        });
        d.ticks(36);
        double facing = d.get(() -> flashed(a));
        double away = d.get(() -> flashed(b));
        d.check("sersemletici bakana çok, sırtı dönüğe az işler: " + facing + " ve " + away, facing > 0.6 && away < facing / 3);
        d.check("canavar sersemler", () -> mobs.get(0).hasEffect(MobEffects.BLINDNESS) && mobs.get(0).hasEffect(MobEffects.SLOWNESS));
        d.run(() -> {
            clear();
            a.heard.clear();
            for (int z = -1; z <= 2; z++) {
                for (int y = 0; y < 3; y++) {
                    level().setBlockAndUpdate(new BlockPos(7, Y + y, z), Blocks.STONE.defaultBlockState());
                }
            }
            drop(Bomb.FLASH, 10.5, Y + 0.2, 0.5);
        });
        d.ticks(36);
        d.check("duvarın arkasındaki oyuncuya işlemez", () -> flashed(a) == 0);
        d.run(() -> GunRange.platform(level()));
    }

    private void smoke() throws Exception {
        d.run(() -> {
            clear();
            stand(a, 0.5, 0.5, -90);
            stand(b, 0.5, 6.5, -90);
            drop(Bomb.SMOKE, 9.5, Y, 0.5);
        });
        d.ticks(90);
        Vec3 near = new Vec3(0.5, Y + 1.6, 0.5);
        Vec3 far = new Vec3(20.5, Y + 1.6, 0.5);
        d.check("sis görüşü iki yönde de keser", () -> Smoke.count() == 1 && Smoke.hides(level(), near, far) && Smoke.hides(level(), far, near));
        d.check("sisin yanından geçen bakış açıktır", () -> !Smoke.hides(level(), new Vec3(0.5, Y + 1.6, 20), new Vec3(20.5, Y + 1.6, 20)));
        float before = d.get(() -> {
            Pillager pillager = EntityTypes.PILLAGER.create(level(), EntitySpawnReason.COMMAND);
            pillager.setPos(17.5, Y, 0.5);
            level().addFreshEntity(pillager);
            ArmedPillagers.arm(pillager, Gun.KZ47);
            // Yerinde dursun: sisin içinden geçip gelmesin.
            pillager.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
            pillager.setTarget(a.player);
            return a.player.getHealth();
        });
        d.ticks(120);
        d.check("silahlı yağmacı sisin arkasına ateş etmez", () -> a.player.getHealth() == before);
        d.ticks(200);
        d.check("sis on sekiz saniyede dağılır", () -> Smoke.count() == 0);
        d.ticks(160);
        d.check("sis dağılınca ateş eder", () -> a.player.getHealth() < before);
        d.run(this::clear);
    }

    private void molotov() throws Exception {
        List<Mob> mobs = new ArrayList<>();
        d.run(() -> {
            clear();
            stand(a, 0.5, 0.5, -90);
            level().setBlockAndUpdate(new BlockPos(11, Y, 2), Blocks.OAK_PLANKS.defaultBlockState());
            mobs.add(spawn(EntityTypes.IRON_GOLEM, 10.5, 1.5));
            mobs.add(spawn(EntityTypes.IRON_GOLEM, 18.5, 0.5));
            Mob safe = spawn(EntityTypes.IRON_GOLEM, 9.5, -1.5);
            safe.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2000));
            mobs.add(safe);
            drop(Bomb.MOLOTOV, 9.5, Y + 2, 0.5);
        });
        d.ticks(40);
        d.check("molotof değdiği yerde yanar", () -> level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(40)).stream().anyMatch(BombEntity::burning));
        d.ticks(60);
        List<Float> lost = d.get(() -> mobs.stream().map(mob -> mob.getMaxHealth() - mob.getHealth()).toList());
        d.check("alevin içindeki yanar, dışındaki ve ateşe dayanıklı olan yanmaz: " + lost, lost.get(0) >= 6 && lost.get(1) == 0 && lost.get(2) == 0);
        d.check("blok tutuşmaz", () -> BlockPos.betweenClosedStream(new BlockPos(4, Y, -5), new BlockPos(15, Y + 3, 6)).noneMatch(pos -> level().getBlockState(pos).is(Blocks.FIRE)));
        d.ticks(80);
        d.check("sekiz saniyede söner", () -> level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(40)).isEmpty());
        d.run(() -> level().setBlockAndUpdate(new BlockPos(11, Y, 2), Blocks.AIR.defaultBlockState()));
    }

    private TurretEntity turret(BlockPos at) {
        return (TurretEntity) level().getBlockEntity(at);
    }

    private void turret() throws Exception {
        BlockPos at = new BlockPos(4, Y, 0);
        d.run(() -> {
            clear();
            stand(a, 1.5, 0.5, -90);
            stand(b, 4.5, 7.5, -90);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.TURRET.get()));
            a.use(at.below(), Direction.UP);
        });
        d.check("taret yere konur", () -> level().getBlockState(at).is(ModBlocks.TURRET.get()) && turret(at) != null);
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ammo(Ammo.NATO_556), 50));
            a.use(at, Direction.UP);
        });
        d.check("mermiyle sağ tıklayınca dolar", () -> turret(at).rounds() == 50 && a.player.getMainHandItem().isEmpty());
        List<Mob> mobs = new ArrayList<>();
        d.run(() -> {
            mobs.add(spawn(EntityTypes.ZOMBIE, 16.5, 0.5));
            mobs.add(spawn(EntityTypes.COW, 11.5, 0.5));
            mobs.add(spawn(EntityTypes.ZOMBIFIED_PIGLIN, 9.5, 4.5));
        });
        int time = 0;
        for (; time < 300 && d.get(() -> mobs.get(0).isAlive()); time += 5) {
            d.ticks(5);
        }
        int used = 50 - d.get(() -> turret(at).rounds());
        d.note("ölçüm taret: 12 bloktaki zombi " + time / 20.0 + " saniyede, " + used + " mermiyle öldü");
        d.check("taret zombiyi öldürür", time < 300 && used >= 3 && used <= 25);
        d.check("inek, sakin piglin ve oyuncular zarar görmez", () -> mobs.get(1).getHealth() == mobs.get(1).getMaxHealth() && mobs.get(2).getHealth() == mobs.get(2).getMaxHealth()
                && b.player.getHealth() == 20 && a.player.getHealth() == 20);
        d.run(() -> {
            clear();
            mobs.clear();
            level().setBlockAndUpdate(at.north(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            mobs.add(spawn(EntityTypes.ZOMBIE, 14.5, 0.5));
        });
        d.ticks(60);
        d.check("kızıltaş sinyali tareti susturur", () -> mobs.get(0).getHealth() == mobs.get(0).getMaxHealth());
        d.run(() -> {
            level().setBlockAndUpdate(at.north(), Blocks.AIR.defaultBlockState());
            for (int z = -2; z <= 2; z++) {
                for (int y = 0; y < 4; y++) {
                    level().setBlockAndUpdate(new BlockPos(10, Y + y, z), Blocks.STONE.defaultBlockState());
                }
            }
        });
        d.ticks(60);
        d.check("duvarın arkasındakine ateş etmez", () -> mobs.get(0).getHealth() == mobs.get(0).getMaxHealth());
        d.run(() -> {
            for (int z = -2; z <= 2; z++) {
                for (int y = 0; y < 4; y++) {
                    level().setBlockAndUpdate(new BlockPos(10, Y + y, z), Blocks.AIR.defaultBlockState());
                }
            }
            mobs.get(0).discard();
            Mob distant = spawn(EntityTypes.ZOMBIE, 30.5, 0.5);
            mobs.set(0, distant);
        });
        d.ticks(60);
        d.check("yirmi dört bloktan uzağa ateş etmez", () -> mobs.get(0).getHealth() == mobs.get(0).getMaxHealth());
        d.run(() -> {
            clear();
            BarrelworksConfig.TURRET_PLAYERS.set(true);
        });
        d.ticks(80);
        d.check("ayarı açılınca yabancı oyuncuya ateş eder, sahibine etmez: " + d.get(() -> b.player.getHealth()), () -> b.player.getHealth() < 20 && a.player.getHealth() == 20);
        int left = d.get(() -> {
            BarrelworksConfig.TURRET_PLAYERS.set(false);
            if (b.player.isDeadOrDying()) {
                b.respawn();
            }
            clear();
            int rounds = turret(at).rounds();
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
            a.breaks(at);
            return rounds;
        });
        d.ticks(5);
        d.check("kırılınca taret ve kalan " + left + " mermi düşer", () -> {
            int rounds = 0;
            int turrets = 0;
            for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(5))) {
                rounds += item.getItem().is(ModItems.ammo(Ammo.NATO_556)) ? item.getItem().getCount() : 0;
                turrets += item.getItem().is(ModBlocks.TURRET.get().asItem()) ? 1 : 0;
            }
            // Yere düşeni yakındaki oyuncu hemen toplayabilir.
            for (Bot bot : List.of(a, b)) {
                rounds += bot.player.getInventory().countItem(ModItems.ammo(Ammo.NATO_556));
                turrets += bot.player.getInventory().countItem(ModBlocks.TURRET.get().asItem());
            }
            return rounds == left && turrets == 1;
        });
        d.check("kapasite aşılmaz", () -> {
            level().setBlockAndUpdate(at, ModBlocks.TURRET.get().defaultBlockState());
            int first = turret(at).load(1000);
            return first == Turret.CAPACITY && turret(at).load(10) == 0;
        });
    }
}
