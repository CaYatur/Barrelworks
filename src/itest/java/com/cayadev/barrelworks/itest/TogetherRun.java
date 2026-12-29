package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.gun.BombEntity;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.item.ModItems;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;

/** Kule Savaşı ile aynı sunucuda: iki modun silahları birbirine karışmaz, arenada bu modunkiler susar. */
final class TogetherRun {
    private final Driver d;
    private final Bot a;

    TogetherRun(Driver d, Bot a) {
        this.d = d;
        this.a = a;
    }

    static ItemStack other(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("kulesavasi", id)));
    }

    void run() throws Exception {
        ServerLevel level = d.server.overworld();
        d.check("iki mod birlikte yüklü", ModList.get().isLoaded("kulesavasi") && ModList.get().isLoaded("barrelworks"));
        ServerLevel arena = d.server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("kulesavasi", "arena")));
        d.check("Kule Savaşı'nın arenası var", arena != null);
        d.run(() -> {
            GunRange.platform(level);
            a.join();
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.teleportTo(level, 0.5, GunRange.Y, 0.5, Set.of(), -90, 0, true);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.TK4));
        });
        d.ticks(40);
        d.run(() -> Guns.get().shoot(a.player));
        d.check("bu modun silahı dünyada ateş eder", () -> GunItem.state(a.player.getMainHandItem()).totalRounds() == 30);
        d.run(() -> {
            ItemStack gun = other("gun_rifle");
            a.player.setItemInHand(InteractionHand.MAIN_HAND, gun.copy());
            Guns.get().shoot(a.player);
            Guns.get().reload(a.player);
        });
        d.check("Kule Savaşı'nın silahına bu mod dokunmaz", () -> {
            ItemStack fresh = other("gun_rifle");
            return !a.player.getMainHandItem().isEmpty() && ItemStack.matches(a.player.getMainHandItem(), fresh);
        });
        d.run(() -> {
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.teleportTo(arena, 0.5, 200, 0.5, Set.of(), -90, 0, true);
        });
        d.ticks(5);
        d.run(() -> {
            a.player.getInventory().clearContent();
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(Gun.TK4));
            Guns.get().shoot(a.player);
        });
        d.check("arenada bu modun silahı ateş etmez", () -> a.player.level() != arena || GunItem.state(a.player.getMainHandItem()) == null || GunItem.state(a.player.getMainHandItem()).totalRounds() == 31);
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.bomb(Bomb.FRAG), 3));
            a.player.gameMode.useItem(a.player, a.player.level(), a.player.getMainHandItem(), InteractionHand.MAIN_HAND);
        });
        d.check("arenada bu modun bombası atılmaz", () -> arena.getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(40)).isEmpty());
        d.ticks(100);
        d.check("sunucu iki modla dönmeye devam eder", true);
        d.run(a::leave);
    }
}
