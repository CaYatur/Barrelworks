package com.cayadev.barrelworks.itest;

import static com.cayadev.barrelworks.itest.ClientItest.get;
import static com.cayadev.barrelworks.itest.ClientItest.mc;
import static com.cayadev.barrelworks.itest.ClientItest.waitFor;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.client.SmokeClouds;
import com.cayadev.barrelworks.core.Attachment;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.RangeTargetEntity;
import com.cayadev.barrelworks.item.ModItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Silahların dışındaki özelliklerin gerçek istemci resimleri: poligon, yağmacı, bombalar, taret. */
final class FeatureShots {
    private final ClientItest c;

    FeatureShots(ClientItest c) {
        this.c = c;
    }

    void run() throws Exception {
        c.command("kill @e[type=barrelworks:target_dummy]");
        pillagers();
        range();
        bombs();
        turret();
        performance();
    }

    private void shot(String name) throws Exception {
        c.report.check("resim tam: " + name, c.shoot(name) == 0);
    }

    private void at(double x, double z, float yaw, float pitch) throws Exception {
        c.command("tp @s " + x + " 150 " + z + " " + yaw + " " + pitch);
        Thread.sleep(500);
    }

    private void hold(ItemStack stack) throws Exception {
        c.put(0, stack);
        get(() -> {
            mc().player.getInventory().setSelectedSlot(0);
            return null;
        });
    }

    private void pillagers() throws Exception {
        hold(ItemStack.EMPTY);
        String[] guns = {"nt9", "hm9", "pg12", "kz47"};
        for (int i = 0; i < guns.length; i++) {
            c.command("summon minecraft:pillager 7 150 " + (-2 + i * 1.7) + " {NoAI:1b,Silent:1b,Tags:[\"deneme\"],Rotation:[90f,0f],equipment:{mainhand:{id:\"barrelworks:gun_" + guns[i] + "\",count:1}}}");
        }
        at(3.2, 0.5, -90, 4);
        Thread.sleep(1500);
        shot("yagmacilar");
        c.command("kill @e[tag=deneme]");
        Thread.sleep(1500);
        c.command("kill @e[type=minecraft:item]");
    }

    private void range() throws Exception {
        BlockPos board = new BlockPos(3, 150, 0);
        c.command("setblock 3 150 0 barrelworks:range_board[facing=west]{count:3,name0:\"Efe\",points0:415,name1:\"Defne\",points1:360,name2:\"Mert\",points2:205}");
        at(1.6, 0.5, -90, 32);
        Thread.sleep(800);
        shot("poligon-pano");
        at(1.2, 2.0, -90, 5);
        get(() -> mc().gameMode.useItemOn(mc().player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(board).add(-0.3, 0, 0), Direction.WEST, board, false)));
        hold(GunItem.full(Gun.TK4));
        waitFor("poligon hedefleri", 15, () -> targets() >= 3);
        Thread.sleep(600);
        shot("poligon");
        // Bir hedefe nişan alıp vurur.
        for (int i = 0; i < 3; i++) {
            get(() -> {
                mc().level.getEntitiesOfClass(RangeTargetEntity.class, new AABB(board).inflate(60)).stream().filter(target -> target.sinceHit(0) < 0)
                        .min(java.util.Comparator.comparingDouble(target -> target.distanceToSqr(mc().player)))
                        .ifPresent(target -> mc().player.lookAt(EntityAnchorArgument.Anchor.EYES, target.position().add(0, 1.1, 0)));
                return null;
            });
            c.key(mc().options.keyAttack, true);
            Thread.sleep(120);
            c.key(mc().options.keyAttack, false);
            Thread.sleep(120);
            if (i == 2) {
                shot("poligon-isabet");
            }
            Thread.sleep(900);
        }
        c.look(-60, 28);
        Thread.sleep(300);
        shot("poligon-suruyor");
        c.command("setblock 3 150 0 minecraft:air");
        Thread.sleep(500);
        c.report.check("pano kırılınca hedefler kalkar", get(this::targets) == 0);
    }

    private int husks() {
        int count = 0;
        for (Entity entity : mc().level.entitiesForRendering()) {
            count += entity.getType() == EntityTypes.HUSK && entity.isAlive() ? 1 : 0;
        }
        return count;
    }

    private int targets() {
        return mc().level.getEntitiesOfClass(RangeTargetEntity.class, new AABB(new BlockPos(3, 150, 0)).inflate(60)).size();
    }

    /** Elindekini sağ tuşla atar. */
    private void toss() throws Exception {
        c.key(mc().options.keyUse, true);
        get(() -> mc().gameMode.useItem(mc().player, InteractionHand.MAIN_HAND));
        c.key(mc().options.keyUse, false);
    }

    private void bombs() throws Exception {
        c.command("summon minecraft:zombie 13 150 -1 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"deneme\"],equipment:{head:{id:\"minecraft:iron_helmet\",count:1}}}");
        c.command("summon minecraft:zombie 15 150 2 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"deneme\"],equipment:{head:{id:\"minecraft:iron_helmet\",count:1}}}");
        for (Bomb bomb : Bomb.values()) {
            at(1.5, 0.5, -90, 6);
            hold(new ItemStack(ModItems.bomb(bomb), 8));
            Thread.sleep(900);
            shot("elde-" + bomb.item());
        }
        // Havada ve patlarken.
        hold(new ItemStack(ModItems.bomb(Bomb.FRAG), 8));
        Thread.sleep(700);
        toss();
        Thread.sleep(450);
        shot("bomba-havada");
        Thread.sleep(2080);
        shot("bomba-patlama");
        Thread.sleep(1500);
        hold(new ItemStack(ModItems.bomb(Bomb.MOLOTOV), 8));
        Thread.sleep(700);
        c.look(-90, 14);
        toss();
        Thread.sleep(3500);
        shot("molotof-alevi");
        Thread.sleep(7000);
        hold(new ItemStack(ModItems.bomb(Bomb.FLASH), 8));
        Thread.sleep(700);
        c.look(-90, 30);
        toss();
        waitFor("beyaz ekran", 5, () -> com.cayadev.barrelworks.client.GunHud.flashNow() > 0.3F);
        shot("sersemletici");
        Thread.sleep(6000);
        // Parça bombası öncekileri öldürdü; sisin arkasında dursunlar diye yenileri gelir.
        for (int[] mob : new int[][] {{26, -1}, {28, 1}, {24, 2}}) {
            c.command("summon minecraft:husk " + mob[0] + " 150 " + mob[1] + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"deneme\"],Rotation:[90f,0f]}");
        }
        c.command("kill @e[type=minecraft:item]");
        hold(new ItemStack(ModItems.bomb(Bomb.SMOKE), 8));
        Thread.sleep(700);
        c.look(-90, 8);
        toss();
        waitFor("sis", 6, () -> SmokeClouds.count() == 1);
        Thread.sleep(3500);
        shot("sis-disaridan");
        // Termal dürbün sisin arkasını gösterir.
        ItemStack thermal = GunItem.full(Gun.KX338);
        GunItem.setState(thermal, GunItem.state(thermal).withOptic(Attachment.Optic.THERMAL_SCOPE).withCharge(60));
        hold(GunItem.full(Gun.KX338));
        c.put(0, thermal);
        c.look(-90, 1);
        Thread.sleep(1200);
        c.key(mc().options.keyUse, true);
        Thread.sleep(1500);
        shot("sis-termal");
        c.key(mc().options.keyUse, false);
        hold(ItemStack.EMPTY);
        at(11, 0.5, -90, 0);
        Thread.sleep(600);
        shot("sis-iceriden");
        c.command("kill @e[tag=deneme]");
        waitFor("sisin dağılması", 25, () -> SmokeClouds.count() == 0);
    }

    private void turret() throws Exception {
        BlockPos place = new BlockPos(5, 150, 0);
        hold(new ItemStack(ModBlocks.TURRET.get()));
        at(2.5, 0.5, -90, 10);
        Thread.sleep(700);
        shot("elde-taret");
        c.command("setblock 5 150 0 barrelworks:sentry_turret[facing=east]");
        hold(new ItemStack(ModItems.ammo(Gun.TK4.ammo()), 64));
        Thread.sleep(700);
        get(() -> mc().gameMode.useItemOn(mc().player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(place), Direction.UP, place, false)));
        hold(ItemStack.EMPTY);
        at(7.7, 2.5, 132, 19);
        Thread.sleep(3500);
        shot("taret");
        for (int[] mob : new int[][] {{14, 2}, {17, -1}, {20, 3}}) {
            c.command("summon minecraft:husk " + mob[0] + " 150 " + mob[1] + " {Silent:1b,PersistenceRequired:1b,Tags:[\"deneme\"],Health:20f}");
        }
        at(3.0, -1.4, -70, 8);
        for (int i = 0; i < 6; i++) {
            Thread.sleep(250);
            shot("taret-ates-" + i);
        }
        Thread.sleep(6000);
        c.report.check("taret canavarları temizler", get(this::husks) == 0);
        c.command("kill @e[tag=deneme]");
        c.command("setblock 5 150 0 minecraft:air");
    }

    private double fps(int seconds) throws Exception {
        double total = 0;
        for (int i = 0; i < seconds; i++) {
            Thread.sleep(1000);
            total += get(() -> mc().getFps());
        }
        return total / seconds;
    }

    private static long memory() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            System.gc();
            Thread.sleep(300);
        }
        return (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) >> 20;
    }

    /** Kare hızı boş elle, silahla ve ateş ederken; iki dakikalık ateşten sonra bellek. Yazılımla çizildiği için oran önemlidir. */
    private void performance() throws Exception {
        at(1.5, 0.5, -90, 6);
        hold(ItemStack.EMPTY);
        Thread.sleep(1500);
        double empty = fps(6);
        hold(GunItem.full(Gun.LT60));
        Thread.sleep(1500);
        double held = fps(6);
        c.key(mc().options.keyAttack, true);
        double firing = fps(6);
        long before = memory();
        for (int i = 0; i < 12; i++) {
            c.put(0, GunItem.full(i % 2 == 0 ? Gun.LT60 : Gun.HM9));
            c.look(-90 + i * 5 - 30, 10);
            Thread.sleep(8000);
        }
        c.key(mc().options.keyAttack, false);
        Thread.sleep(12000);
        long after = memory();
        c.report.note(String.format("ölçüm istemci: boş elle %.0f kare, silahla %.0f, ateş ederken %.0f; bellek %d MB -> %d MB", empty, held, firing, before, after));
        c.report.check("silah tutmak kareyi yarıya indirmez", held > empty * 0.5 && firing > empty * 0.4);
        c.report.check("uzun ateşte istemcinin belleği birikmez", after - before < 120);
    }
}
