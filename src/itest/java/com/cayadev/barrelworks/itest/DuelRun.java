package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.core.BallisticSet;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.item.ModItems;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

/** İki oyuncu birbirine karşı: sağa sola kaçar, nişanı şaşar, doldurur. Mermi hesabı ve ölümler doğru işlemeli. */
final class DuelRun {
    private static final int Y = GunRange.Y;
    private static final int ROUNDS = 12;
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private record Kit(String name, Gun gun, BallisticSet set, double far) {
    }

    private static final List<Kit> KITS = List.of(new Kit("NT-9 zırhsız", Gun.NT9, null, 12), new Kit("TK-4 zırhsız", Gun.TK4, null, 25), new Kit("TK-4 balistik II", Gun.TK4, BallisticSet.TWO, 25),
            new Kit("KZ-47 balistik III", Gun.KZ47, BallisticSet.THREE, 25), new Kit("PG-12 balistik I", Gun.PG12, BallisticSet.ONE, 7), new Kit("KX-338 balistik III", Gun.KX338, BallisticSet.THREE, 34));

    /** Dövüşen: nişanının kayması yavaş yavaş değişir. */
    private static final class Fighter {
        final Bot bot;
        double side;
        double drift;
        double lift;
        int next;
        int wins;
        int shots;

        Fighter(Bot bot) {
            this.bot = bot;
        }
    }

    private final Driver d;
    private final Fighter a;
    private final Fighter b;
    private final Random random = new Random(7);

    DuelRun(Driver d, Bot a, Bot b) {
        this.d = d;
        this.a = new Fighter(a);
        this.b = new Fighter(b);
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    void run() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("gamerule natural_health_regeneration true");
        d.console("gamerule immediate_respawn true");
        d.console("time set noon");
        d.run(() -> {
            GunRange.platform(level());
            for (Fighter one : List.of(a, b)) {
                one.bot.join();
                one.bot.player.setGameMode(GameType.SURVIVAL);
                one.bot.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), 0, 0, true);
            }
        });
        d.ticks(80);
        for (Kit kit : KITS) {
            duel(kit);
        }
        d.run(() -> {
            a.bot.leave();
            b.bot.leave();
        });
    }

    private void ready(Fighter one, Kit kit, double x, float yaw) {
        if (one.bot.player.isDeadOrDying()) {
            one.bot.respawn();
        }
        var player = one.bot.player;
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        player.removeAllEffects();
        player.setHealth(20);
        player.getFoodData().setFoodLevel(20);
        one.bot.vulnerable();
        player.teleportTo(level(), x, Y, 0.5, Set.of(), yaw, 0, true);
        for (int i = 0; i < 4; i++) {
            List<Item> worn = kit.set() == null ? List.of() : GunRange.ballistic(kit.set());
            player.setItemSlot(SLOTS.get(i), worn.isEmpty() ? ItemStack.EMPTY : new ItemStack(worn.get(i)));
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(kit.gun()));
        player.getInventory().setItem(10, new ItemStack(ModItems.ammo(kit.gun().ammo()), 64));
        player.getInventory().setItem(11, new ItemStack(ModItems.ammo(kit.gun().ammo()), 64));
        Guns.get().setAds(player, true);
        one.shots = 0;
        one.next = 10 + random.nextInt(10);
        one.side = random.nextBoolean() ? 0.12 : -0.12;
    }

    private int rounds(Fighter one, Kit kit) {
        return GunItem.state(one.bot.player.getMainHandItem()).totalRounds() + one.bot.player.getInventory().countItem(ModItems.ammo(kit.gun().ammo()));
    }

    /** Bir tick: kaçar, nişan alır, zamanı gelince ateş eder, bitince doldurur. */
    private void act(Fighter me, Fighter foe, Kit kit) {
        var player = me.bot.player;
        if (player.isDeadOrDying()) {
            return;
        }
        if (random.nextInt(14) == 0 || Math.abs(player.getZ() + me.side - 0.5) > 4) {
            me.side = -me.side;
        }
        if (Math.abs(player.getZ() + me.side - 0.5) <= 4) {
            player.setPos(player.getX(), Y, player.getZ() + me.side);
        }
        me.drift = me.drift * 0.92 + random.nextGaussian() * 0.10;
        me.lift = me.lift * 0.92 + random.nextGaussian() * 0.07;
        var at = foe.bot.player.position();
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at.add(0, 1.15 + me.lift, me.drift));
        if (--me.next > 0) {
            return;
        }
        int before = GunItem.state(player.getMainHandItem()).totalRounds();
        if (before == 0) {
            Guns.get().reload(player);
            me.next = kit.gun().emptyReloadTicks() + (kit.gun().shellByShell() ? kit.gun().clip() * 14 : 4);
            return;
        }
        Guns.get().shoot(player);
        me.shots += before - GunItem.state(player.getMainHandItem()).totalRounds();
        me.next = Math.max(1, (int) Math.ceil(kit.gun().ticksPerShot())) + (kit.gun().sidearm() || kit.gun() == Gun.KX338 ? 4 : 0);
    }

    private void duel(Kit kit) throws Exception {
        a.wins = b.wins = 0;
        int total = 0;
        int longest = 0;
        boolean fair = true;
        boolean ended = true;
        boolean named = true;
        for (int round = 0; round < ROUNDS; round++) {
            d.run(() -> {
                level().getEntities(a.bot.player, new AABB(a.bot.player.blockPosition()).inflate(80)).stream().filter(entity -> entity != b.bot.player).forEach(net.minecraft.world.entity.Entity::discard);
                ready(a, kit, 0.5, -90);
                ready(b, kit, 0.5 + kit.far(), 90);
            });
            d.ticks(3);
            int startA = d.get(() -> rounds(a, kit));
            int startB = d.get(() -> rounds(b, kit));
            int time = 0;
            boolean turn = round % 2 == 0;
            int[] count = new int[2];
            for (; time < 2400; time++) {
                boolean over = d.get(() -> {
                    act(turn ? a : b, turn ? b : a, kit);
                    act(turn ? b : a, turn ? a : b, kit);
                    if (!a.bot.player.isDeadOrDying()) {
                        count[0] = rounds(a, kit);
                    }
                    if (!b.bot.player.isDeadOrDying()) {
                        count[1] = rounds(b, kit);
                    }
                    return a.bot.player.isDeadOrDying() || b.bot.player.isDeadOrDying();
                });
                if (over) {
                    break;
                }
                d.ticks(1);
            }
            boolean aLives = d.get(() -> a.bot.player.isAlive());
            boolean bLives = d.get(() -> b.bot.player.isAlive());
            ended &= time < 2400;
            Fighter winner = aLives ? a : bLives ? b : null;
            if (winner != null) {
                winner.wins++;
                int start = winner == a ? startA : startB;
                int left = count[winner == a ? 0 : 1];
                fair &= start - left == winner.shots;
                if (start - left != winner.shots) {
                    d.note("mermi hesabı tutmadı: " + kit.name() + " başta " + start + ", kaldı " + left + ", atılan " + winner.shots);
                }
            }
            total += time;
            longest = Math.max(longest, time);
        }
        d.note("ölçüm düello " + kit.name() + ", " + Math.round(kit.far()) + " blok: ortalama " + Math.round(total / 2.0 / ROUNDS) / 10.0 + " sn, en uzun " + longest / 20 + " sn, " + a.wins + "-" + b.wins);
        d.check("düellolar biter: " + kit.name(), ended);
        d.check("mermi ne kaybolur ne çoğalır: " + kit.name(), fair && named);
        d.check("iki taraf da kazanabilir: " + kit.name(), a.wins > 0 && b.wins > 0);
    }
}
