package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Attachment;
import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.Rest;
import com.cayadev.barrelworks.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Eklenti eşyaları, silahın ömrü ve onarımı, siperden destek, pilli dürbünler. */
final class PartRange {
    private static final BlockPos AT = new BlockPos(-2, GunRange.Y, 0);

    private final Driver d;
    private final Bot a;

    PartRange(Driver d, Bot a) {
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
            a.at(0, GunRange.Y, 0);
            level().setBlockAndUpdate(AT, ModBlocks.GUN_BENCH.get().defaultBlockState().setValue(GunBenchBlock.TIER, 3));
        });
        d.ticks(20);
        parts();
        life();
        braced();
        scopes();
        d.run(a::leave);
    }

    private GunState state() {
        return GunItem.state(a.player.getMainHandItem());
    }

    private int count(String item) {
        return Workbench.count(a.player.getInventory(), item);
    }

    private void hold(Gun gun, GunState state) {
        a.player.getInventory().clearContent();
        a.player.getInventory().setSelectedSlot(0);
        ItemStack stack = new ItemStack(ModItems.gun(gun));
        GunItem.setState(stack, state);
        a.player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private void parts() {
        d.check("eklentisi olmayan takamaz", () -> {
            hold(Gun.TK4, GunState.defaultFor(Gun.TK4));
            Guns.get().refit(a.player, 1, Muzzle.SUPPRESSOR.ordinal());
            return state().muzzle() == Muzzle.NONE;
        });
        d.check("takılan çantadan gider, değişince eskisi döner", () -> {
            a.player.getInventory().add(new ItemStack(ModItems.attachment("suppressor")));
            a.player.getInventory().add(new ItemStack(ModItems.attachment("compensator")));
            Guns.get().refit(a.player, 1, Muzzle.SUPPRESSOR.ordinal());
            boolean first = state().suppressed() && count("barrelworks:attach_suppressor") == 0;
            Guns.get().refit(a.player, 1, Muzzle.COMPENSATOR.ordinal());
            boolean second = state().muzzle() == Muzzle.COMPENSATOR && count("barrelworks:attach_suppressor") == 1 && count("barrelworks:attach_compensator") == 0;
            Guns.get().refit(a.player, 1, Muzzle.NONE.ordinal());
            return first && second && state().muzzle() == Muzzle.NONE && count("barrelworks:attach_compensator") == 1;
        });
        d.check("aynı eklentiyi yeniden istemek bir şey harcamaz", () -> {
            Guns.get().refit(a.player, 1, Muzzle.SUPPRESSOR.ordinal());
            Guns.get().refit(a.player, 1, Muzzle.SUPPRESSOR.ordinal());
            return state().suppressed() && count("barrelworks:attach_suppressor") == 0;
        });
        d.check("silaha uymayan eklenti harcanmaz", () -> {
            hold(Gun.NT9, GunState.defaultFor(Gun.NT9));
            a.player.getInventory().add(new ItemStack(ModItems.attachment("scope_8x")));
            Guns.get().refit(a.player, 0, Optic.SCOPE_8X.ordinal());
            return state().optic() == Optic.IRON && count("barrelworks:attach_scope_8x") == 1;
        });
        d.check("uzatılmış şarjör çıkınca fazla mermi çantaya döner", () -> {
            hold(Gun.TK4, GunState.defaultFor(Gun.TK4).withMag(Gun.TK4, Mag.EXTENDED).withAmmo(42, true));
            Guns.get().refit(a.player, 2, Mag.STANDARD.ordinal());
            return state().loaded() == 30 && count("barrelworks:" + Ammo.NATO_556.item()) == 12 && count("barrelworks:attach_extended") == 1;
        });
        d.check("her eklentinin eşyası ve tezgâh tarifi var", () -> Attachment.items().stream().allMatch(key -> ModItems.attachment(key) != null
                && com.cayadev.barrelworks.core.Bench.get("attach_" + key) != null));
    }

    private void life() throws Exception {
        d.run(() -> hold(Gun.TK4, GunState.defaultFor(Gun.TK4).withFired(2998)));
        d.ticks(10);
        for (int i = 0; i < 4; i++) {
            d.run(() -> Guns.get().shoot(a.player));
            d.ticks(12);
        }
        d.check("silah 3.000 atışta tutukluk yapar: " + d.get(() -> state().fired() + " atış, " + state().totalRounds() + " mermi"),
                () -> state().fired() == 3000 && state().totalRounds() == 29);
        d.check("çelik yoksa onarılmaz", () -> !Workbench.repair(a.player, AT, 0));
        d.check("dört çelikle yepyeni olur", () -> {
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 5));
            return Workbench.repair(a.player, AT, 0) && state().fired() == 0 && count("barrelworks:steel") == 1;
        });
        d.run(() -> Guns.get().shoot(a.player));
        d.check("onarılan silah ateş eder", () -> state().totalRounds() == 28 && state().fired() == 1);
        d.run(() -> {
            BarrelworksConfig.GUN_WEAR.set(false);
            hold(Gun.TK4, GunState.defaultFor(Gun.TK4).withFired(5000));
        });
        d.ticks(12);
        d.run(() -> Guns.get().shoot(a.player));
        d.check("ayar kapalıyken silah yıpranmaz", () -> state().totalRounds() == 30 && state().fired() == 5000);
        d.run(() -> BarrelworksConfig.GUN_WEAR.set(true));
    }

    private void braced() throws Exception {
        d.run(() -> {
            hold(Gun.TK4, GunState.defaultFor(Gun.TK4));
            a.player.teleportTo(level(), 0.5, GunRange.Y, 0.5, java.util.Set.of(), -90, 0, true);
        });
        d.ticks(5);
        BlockPos front = new BlockPos(1, GunRange.Y, 0);
        d.check("açık alanda destek yoktur", () -> !Rest.braced(a.player, 0));
        d.check("önündeki bloğun üstüne dayanır", () -> {
            level().setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
            return Rest.braced(a.player, 0) && !Rest.braced(a.player, 0.2);
        });
        d.check("çite dayanır", () -> {
            level().setBlockAndUpdate(front, Blocks.OAK_FENCE.defaultBlockState());
            return Rest.braced(a.player, 0);
        });
        d.check("yüzünün önündeki duvar destek değildir", () -> {
            level().setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
            level().setBlockAndUpdate(front.above(), Blocks.STONE.defaultBlockState());
            return !Rest.braced(a.player, 0);
        });
        d.check("köşeye dayanır", () -> {
            level().setBlockAndUpdate(front, Blocks.AIR.defaultBlockState());
            level().setBlockAndUpdate(front.above(), Blocks.AIR.defaultBlockState());
            level().setBlockAndUpdate(front.above().south(), Blocks.STONE.defaultBlockState());
            boolean corner = Rest.braced(a.player, 0);
            level().setBlockAndUpdate(front.above().south(), Blocks.AIR.defaultBlockState());
            return corner;
        });
    }

    private void scopes() throws Exception {
        d.run(() -> {
            hold(Gun.KX338, GunState.defaultFor(Gun.KX338).withOptic(Optic.NIGHT_SCOPE));
            Guns.get().setAds(a.player, true);
        });
        d.ticks(80);
        d.check("kızıltaşsız gece dürbünü çalışmaz", () -> state().charge() == 0);
        d.run(() -> a.player.getInventory().add(new ItemStack(Items.REDSTONE, 3)));
        d.ticks(30);
        d.check("bir kızıltaş alır", () -> state().charge() > 50 && count("minecraft:redstone") == 2);
        int before = d.get(() -> state().charge());
        d.ticks(200);
        int after = d.get(() -> state().charge());
        d.check("saniyede bir pil harcar: " + before + " -> " + after, Math.abs(before - after - 10) <= 1);
        d.run(() -> Guns.get().setAds(a.player, false));
        d.ticks(5);
        int rest = d.get(() -> state().charge());
        d.ticks(60);
        d.check("bakmazken pil harcanmaz", () -> state().charge() == rest);
        d.run(() -> {
            GunItem.setState(a.player.getMainHandItem(), state().withCharge(1));
            Guns.get().setAds(a.player, true);
        });
        d.ticks(110);
        d.check("pil bitince sıradaki kızıltaşı alır", () -> state().charge() > 50 && count("minecraft:redstone") == 1);
        d.run(() -> Guns.get().setAds(a.player, false));
    }
}
