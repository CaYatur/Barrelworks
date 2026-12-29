package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.BallisticSet;
import com.cayadev.barrelworks.core.BallisticSet.Piece;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.effect.ModEffects;
import com.cayadev.barrelworks.gun.ArmorValues;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.item.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;

/** Balistik set: kılıca karşı, yavaşlatma, büyü, yükseltme, onarım; kanama ve bandaj. */
final class ArmorRange {
    private static final BlockPos AT = new BlockPos(0, GunRange.Y, 2);
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private final Driver d;
    private final Bot a;
    private final Bot b;

    ArmorRange(Driver d, Bot a, Bot b) {
        this.d = d;
        this.a = a;
        this.b = b;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    void run() throws Exception {
        d.run(() -> {
            GunRange.platform(level());
            a.join();
            b.join();
            for (Bot bot : List.of(a, b)) {
                bot.player.setGameMode(GameType.SURVIVAL);
            }
            a.at(0, GunRange.Y, 0);
            b.at(3, GunRange.Y, 0);
            level().setBlockAndUpdate(AT, ModBlocks.GUN_BENCH.get().defaultBlockState().setValue(GunBenchBlock.TIER, 3));
        });
        // Yeni doğan oyuncunun dokunulmazlığı geçsin.
        d.ticks(70);
        sword();
        slowdown();
        enchantments();
        raise();
        repair();
        bleeding();
        d.run(() -> {
            a.leave();
            b.leave();
        });
    }

    private void dress(BallisticSet set) {
        for (int i = 0; i < 4; i++) {
            b.player.setItemSlot(SLOTS.get(i), set == null ? ItemStack.EMPTY : new ItemStack(ModItems.armor(set, Piece.values()[i])));
        }
    }

    private void sword() throws Exception {
        int[] plan = {10, 11, 12};
        for (BallisticSet set : BallisticSet.values()) {
            // Zırhın puanı giyildikten sonraki tickte işler.
            d.run(() -> dress(set));
            d.ticks(3);
            int hits = d.get(() -> {
                b.player.getFoodData().setFoodLevel(10);
                b.player.setHealth(20);
                int count = 0;
                while (b.player.getHealth() > 0.01F && count < 40) {
                    float before = b.player.getHealth();
                    b.player.damageCooldownTime = 0;
                    // Öldürmeden sayılır: son vuruşta can geri verilir.
                    b.player.setHealth(200);
                    b.player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
                    b.player.setHealth(200);
                    b.player.hurtServer(level(), level().damageSources().playerAttack(a.player), 7);
                    float lost = 200 - b.player.getHealth();
                    b.player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20);
                    b.player.setHealth(Math.max(0.005F, before - lost));
                    count++;
                }
                b.player.setHealth(20);
                return count;
            });
            d.check("elmas kılıç " + set.level() + ". seviye seti " + hits + " vuruşta öldürür", hits == plan[set.ordinal()]);
        }
    }

    private void slowdown() throws Exception {
        d.run(() -> dress(null));
        d.ticks(3);
        double bare = d.get(() -> b.player.getAttributeValue(Attributes.MOVEMENT_SPEED));
        for (BallisticSet set : BallisticSet.values()) {
            d.run(() -> dress(set));
            d.ticks(3);
            double share = d.get(() -> b.player.getAttributeValue(Attributes.MOVEMENT_SPEED)) / bare;
            d.check(set.level() + ". seviyede hız payı " + share, Math.abs(share - (1 - set.slowdown())) < 1e-4);
        }
    }

    private void enchantments() {
        d.check("Mermiden Koruma IV üçüncü seviyeyi yüzde 80 sınırında tutar", () -> {
            dress(BallisticSet.THREE);
            var all = level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            b.player.getItemBySlot(EquipmentSlot.CHEST).enchant(all.getOrThrow(Enchantments.PROJECTILE_PROTECTION), 4);
            double body = ArmorValues.protection(b.player, HitZone.BODY);
            double head = ArmorValues.protection(b.player, HitZone.HEAD);
            return Math.abs(body - 0.80) < 1e-6 && Math.abs(head - 0.70) < 1e-6;
        });
        d.check("set büyü masasında büyülenebilir", () -> new ItemStack(ModItems.armor(BallisticSet.ONE, Piece.BOOTS)).isEnchantable());
    }

    private void raise() {
        d.check("giyilen parça üstünde yükselir: büyü, ad ve yıpranma kalır", () -> {
            a.player.getInventory().clearContent();
            var all = level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            ItemStack vest = new ItemStack(ModItems.armor(BallisticSet.ONE, Piece.CHESTPLATE));
            vest.enchant(all.getOrThrow(Enchantments.PROTECTION), 3);
            vest.setDamageValue(50);
            a.player.setItemSlot(EquipmentSlot.CHEST, vest);
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 2));
            a.player.getInventory().add(new ItemStack(Items.DIAMOND, 5));
            a.player.getInventory().add(new ItemStack(Items.NETHERITE_SCRAP, 2));
            int first = Workbench.craft(a.player, AT, "ballistic_chestplate_2", 1);
            int second = Workbench.craft(a.player, AT, "ballistic_chestplate_3", 1);
            ItemStack worn = a.player.getItemBySlot(EquipmentSlot.CHEST);
            return first == 1 && second == 1 && worn.is(ModItems.armor(BallisticSet.THREE, Piece.CHESTPLATE)) && worn.getDamageValue() == 50
                    && worn.isEnchanted() && Workbench.count(a.player.getInventory(), "minecraft:diamond") == 1
                    && Workbench.count(a.player.getInventory(), "barrelworks:steel") == 0 && ArmorValues.piece(a.player, EquipmentSlot.CHEST) > 0.7599;
        });
        d.check("alt seviye olmadan üst seviye yapılamaz", () -> {
            a.player.getInventory().clearContent();
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 64));
            a.player.getInventory().add(new ItemStack(Items.DIAMOND, 64));
            return Workbench.craft(a.player, AT, "ballistic_boots_2", 1) == 0;
        });
    }

    private void repair() {
        d.check("giyilen zırh çelikle onarılır", () -> {
            a.player.getInventory().clearContent();
            ItemStack boots = new ItemStack(ModItems.armor(BallisticSet.TWO, Piece.BOOTS));
            int max = boots.getMaxDamage();
            boots.setDamageValue(max * 3 / 5);
            a.player.setItemSlot(EquipmentSlot.FEET, boots);
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 2));
            int slot = -1;
            for (int i = 0; i < a.player.getInventory().getContainerSize(); i++) {
                if (a.player.getInventory().getItem(i) == a.player.getItemBySlot(EquipmentSlot.FEET)) {
                    slot = i;
                }
            }
            int need = Workbench.repairSteel(boots);
            boolean part = Workbench.repair(a.player, AT, slot);
            int left = a.player.getItemBySlot(EquipmentSlot.FEET).getDamageValue();
            a.player.getInventory().add(new ItemStack(ModItems.STEEL.get(), 5));
            boolean whole = Workbench.repair(a.player, AT, slot);
            return need == 3 && part && left == max * 3 / 5 - max / 2 && whole && a.player.getItemBySlot(EquipmentSlot.FEET).getDamageValue() == 0
                    && Workbench.count(a.player.getInventory(), "barrelworks:steel") == 4 && !Workbench.repair(a.player, AT, slot);
        });
    }

    private float shoot(Gun gun, LivingEntity target) throws Exception {
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, GunItem.full(gun));
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getBoundingBox().getCenter().add(0, 0.05, 0));
            Guns.get().setAds(a.player, true);
        });
        d.ticks(25);
        return d.get(() -> {
            float before = target.getHealth();
            a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getBoundingBox().getCenter().add(0, 0.05, 0));
            Guns.get().shoot(a.player);
            return before - target.getHealth();
        });
    }

    private void rest(BallisticSet set) {
        dress(set);
        b.player.removeAllEffects();
        b.player.getFoodData().setFoodLevel(10);
        b.player.setHealth(20);
    }

    private boolean bleeds(LivingEntity who) {
        return who.hasEffect(ModEffects.BLEEDING);
    }

    private void bleeding() throws Exception {
        d.run(() -> rest(null));
        shoot(Gun.NT9, b.player);
        d.check("5,5 hasar kanatmaz", () -> !bleeds(b.player));
        d.run(() -> rest(null));
        float lost = shoot(Gun.KZ47, b.player);
        d.check("zırhsıza KZ-47 kanatır: " + lost, () -> bleeds(b.player));
        d.ticks(215);
        float after = d.get(() -> b.player.getHealth());
        d.check("kanama on saniyede beş can götürür: " + after, Math.abs(after - (20 - lost - 5)) < 0.01 && !d.get(() -> bleeds(b.player)));
        d.run(() -> rest(BallisticSet.THREE));
        shoot(Gun.KZ47, b.player);
        d.check("üçüncü seviye set KZ-47 kanatmasını önler", () -> !bleeds(b.player));
        d.run(() -> {
            rest(null);
            ModEffects.wound(b.player, 7);
            b.player.setHealth(2.5F);
        });
        d.ticks(215);
        d.check("kanama öldürmez", () -> b.player.isAlive() && Math.abs(b.player.getHealth() - 1) < 0.01);
        d.run(() -> {
            rest(null);
            ModEffects.wound(b.player, 7);
            b.player.getInventory().clearContent();
            b.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BANDAGE.get(), 2));
            b.player.gameMode.useItem(b.player, level(), b.player.getMainHandItem(), InteractionHand.MAIN_HAND);
        });
        d.ticks(15);
        d.check("bandaj yarıda durdurmaz", () -> bleeds(b.player));
        d.ticks(25);
        d.check("bandaj kanamayı durdurur ve bir tane harcanır", () -> !bleeds(b.player) && b.player.getMainHandItem().getCount() == 1);
        d.run(() -> b.player.gameMode.useItem(b.player, level(), b.player.getMainHandItem(), InteractionHand.MAIN_HAND));
        d.ticks(40);
        d.check("kanama yokken bandaj harcanmaz", () -> b.player.getMainHandItem().getCount() == 1);
        d.run(() -> {
            BarrelworksConfig.BLEEDING.set(false);
            rest(null);
        });
        shoot(Gun.KZ47, b.player);
        d.check("ayar kapalıyken kanama olmaz", () -> !bleeds(b.player));
        d.run(() -> {
            BarrelworksConfig.BLEEDING.set(true);
            rest(null);
            b.at(-20, GunRange.Y, 0);
        });
        for (var type : List.of(EntityTypes.COW, EntityTypes.ZOMBIE, EntityTypes.IRON_GOLEM)) {
            Mob mob = d.get(() -> {
                Mob made = (Mob) type.create(level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                made.setNoAi(true);
                made.snapTo(4, GunRange.Y, 0.5, 90, 0);
                made.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
                made.setHealth(100);
                level().addFreshEntity(made);
                return made;
            });
            d.ticks(5);
            shoot(Gun.KZ47, mob);
            d.check(type.toShortString() + (type == EntityTypes.COW ? " kanar" : " kanamaz"), () -> mob.getHealth() < 99 && bleeds(mob) == (type == EntityTypes.COW));
            d.run(mob::discard);
        }
    }
}
