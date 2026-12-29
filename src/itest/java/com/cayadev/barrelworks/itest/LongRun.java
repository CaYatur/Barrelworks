package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.ArmedPillagers;
import com.cayadev.barrelworks.gun.BombEntity;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.Smoke;
import com.cayadev.barrelworks.world.TurretEntity;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Bir saatlik oyun süresi hızlandırılmış geçer: durmadan ateş, bomba, yağmacı ve taret. Bellek ve tick süresi ölçülür. */
public final class LongRun {
    private static final int Y = GunRange.Y;
    private static final int LENGTH = 72_000;
    private final Driver d;
    private final List<Bot> bots;
    private BlockPos place;
    private int clock;
    /** Gerçekten çıkan atış, atılan bomba ve gelen yağmacı. */
    private int shots;
    private int bombs;
    private int pillagers;
    private final Random random = new Random(11);

    LongRun(Driver d, List<Bot> bots) {
        this.d = d;
        this.bots = bots;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    private static long memory() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            System.gc();
            Thread.sleep(300);
        }
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) >> 20;
    }

    void run() throws Exception {
        BlockPos turret = new BlockPos(20, Y, 5);
        d.console("gamerule spawn_mobs false");
        d.run(() -> {
            GunRange.platform(level());
            for (int i = 0; i < bots.size(); i++) {
                Bot bot = bots.get(i);
                bot.join();
                bot.player.setGameMode(GameType.CREATIVE);
                bot.player.teleportTo(level(), 0.5, Y, -4.5 + i * 3, Set.of(), -90, 0, true);
            }
            level().setBlockAndUpdate(turret, ModBlocks.TURRET.get().defaultBlockState());
        });
        d.ticks(100);
        // Hiçbir şey yokken bir tick.
        long quietStart = d.spent;
        d.ticks(200);
        double quiet = (d.spent - quietStart) / 200 / 1e6;
        d.console("tick sprint 10d");
        long first = 0;
        long spent = d.spent;
        d.slowest = 0;
        place = turret;
        d.run(() -> NeoForge.EVENT_BUS.register(this));
        for (int part = 1; part <= 10; part++) {
            d.ticks(LENGTH / 10);
            long now = memory();
            first = part == 1 ? now : first;
            d.note("uzun oturum yüzde " + part * 10 + ": bellek " + now + " MB");
        }
        d.run(() -> NeoForge.EVENT_BUS.unregister(this));
        double average = (d.spent - spent) / (double) LENGTH / 1e6;
        double slowest = d.slowest / 1e6;
        d.console("tick sprint stop");
        d.run(() -> level().getEntities((Entity) null, new AABB(turret).inflate(100), entity -> entity instanceof BombEntity || entity instanceof Pillager).forEach(Entity::discard));
        d.ticks(420);
        long last = memory();
        int entities = d.get(() -> level().getEntities((Entity) null, new AABB(turret).inflate(100), entity -> !bots.stream().anyMatch(bot -> bot.player == entity)).size());
        d.note(String.format("ölçüm uzun oturum: %d tick, boşken %.2f ms, çatışmada ortalama %.2f ms, en yavaş %.0f ms, bellek %d MB -> %d MB, geride %d varlık",
                LENGTH, quiet, average, slowest, first, last, entities));
        d.note("ölçüm uzun oturum: " + shots + " atış, " + bombs + " bomba, " + pillagers + " yağmacı");
        d.check("oturum boyunca ateş edildi", shots > 5000);
        d.check("çatışmada tick bütçenin beşte birini geçmez", average < 10);
        d.check("bir saatte bellek birikmez", last - first < 60);
        d.check("sis bulutları temizlenir", () -> Smoke.count() == 0);
        d.check("yerde varlık birikmez", entities < 200);
        d.run(() -> bots.forEach(Bot::leave));
    }

    /** Sahne sunucunun kendi tick'inde yürür; dışarıdan beklemek denemeyi yavaşlatırdı. */
    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (clock % 40 == 0) {
            scene(clock / 40, place);
        }
        if (clock++ % 2 == 0) {
            bots.forEach(bot -> Guns.get().shoot(bot.player));
        }
    }

    private void scene(int step, BlockPos turret) {
        for (Bot bot : bots) {
            if (bot.player.isDeadOrDying()) {
                bot.respawn();
            }
            bot.player.setGameMode(GameType.CREATIVE);
            // Yaratıcıda silah yıpranmaz; atış şarjörden eksilenle sayılır.
            ItemStack held = bot.player.getMainHandItem();
            shots += GunItem.of(held) == null ? 0 : Math.max(0, GunItem.state(GunItem.full(GunItem.of(held))).totalRounds() - GunItem.state(held).totalRounds());
            // Her seferinde başka silah; rokete sıra az gelir.
            Gun gun = Gun.values()[random.nextInt(Gun.values().length)];
            bot.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(gun.isLauncher() && step % 10 != 0 ? Gun.LT60 : gun));
            bot.player.setYRot(-90 + random.nextInt(50) - 25);
            bot.player.setXRot(random.nextInt(20) - 8);
        }
        if (step % 5 == 0) {
            bombs++;
            BombEntity.toss(level(), bots.get(step / 5 % bots.size()).player, Bomb.values()[step / 5 % 4]);
        }
        if (step % 4 == 0) {
            Pillager pillager = EntityTypes.PILLAGER.create(level(), EntitySpawnReason.COMMAND);
            pillager.setPos(12 + random.nextInt(25), Y, random.nextInt(12) - 6);
            level().addFreshEntity(pillager);
            pillagers++;
            ArmedPillagers.arm(pillager, Gun.HM9);
            pillager.setTarget(bots.get(0).player);
        }
        if (step % 50 == 0) {
            GunRange.platform(level());
            level().setBlockAndUpdate(turret, ModBlocks.TURRET.get().defaultBlockState());
        }
        if (level().getBlockEntity(turret) instanceof TurretEntity full) {
            full.load(100);
        }
    }
}
