package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.core.Round;
import com.cayadev.barrelworks.effect.ModEffects;
import com.cayadev.barrelworks.gun.BombEntity;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.item.AmmoBoxItem;
import com.cayadev.barrelworks.item.AmmoVestItem;
import com.cayadev.barrelworks.item.Gear;
import com.cayadev.barrelworks.item.GearItem;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.Worn;
import com.cayadev.barrelworks.world.AmmoCrateEntity;
import com.cayadev.barrelworks.world.GunRackEntity;
import com.cayadev.barrelworks.world.Gunsmith;
import com.cayadev.barrelworks.world.LandmineEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 0.7.0'ın eklediği silahlar, eşyalar, bloklar, köylü ve gelişimler. */
final class FieldRun {
    private static final int Y = GunRange.Y;
    private final Driver d;
    private final Bot a;
    private final Bot b;

    FieldRun(Driver d, Bot a, Bot b) {
        this.d = d;
        this.a = a;
        this.b = b;
    }

    private interface Part {
        void run() throws Exception;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    void run() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("gamerule natural_health_regeneration false");
        d.console("gamerule keep_inventory false");
        d.console("difficulty normal");
        d.console("time set midnight");
        d.run(() -> {
            GunRange.platform(level());
            for (Bot bot : List.of(a, b)) {
                bot.join();
                bot.player.setGameMode(GameType.SURVIVAL);
            }
        });
        d.ticks(80);
        part("kollu tüfek", this::lever);
        part("toplu tabanca ve sessiz tüfek", this::revolver);
        part("bomba atar", this::launcher);
        part("bıçak", this::knife);
        part("sağlık", this::medicine);
        part("gözlük ve maske", this::goggles);
        part("kamuflaj", this::camouflage);
        part("yelek", this::vest);
        part("paraşüt", this::parachute);
        part("onarım seti ve boya", this::care);
        part("kum torbası", this::sandbag);
        part("dikenli tel", this::wire);
        part("mayın", this::mine);
        part("uzaktan patlayıcı", this::charge);
        part("raf ve sandık", this::storage);
        part("silahçı", this::gunsmith);
        part("gelişimler", this::advancements);
        part("kapatılan eşyalar", this::disabled);
        d.run(() -> {
            a.leave();
            b.leave();
        });
    }

    private void part(String name, Part part) throws Exception {
        d.run(() -> {
            GunRange.platform(level());
            for (var entity : level().getEntities(a.player, new AABB(a.player.blockPosition()).inflate(80))) {
                if (entity != b.player) {
                    entity.discard();
                }
            }
            for (Bot bot : List.of(a, b)) {
                if (bot.player.isDeadOrDying()) {
                    bot.respawn();
                    bot.player.setGameMode(GameType.SURVIVAL);
                }
                bot.player.closeContainer();
                bot.player.getInventory().clearContent();
                bot.player.getInventory().setSelectedSlot(0);
                bot.player.removeAllEffects();
                bot.player.clearFire();
                bot.player.setShiftKeyDown(false);
                bot.player.setHealth(20);
                bot.player.stopUsingItem();
                bot.vulnerable();
            }
            stand(a, 0.5, 0.5, -90);
            stand(b, 0.5, -6.5, -90);
        });
        d.ticks(8);
        try {
            part.run();
        } catch (Exception | Error e) {
            Barrelworks.LOGGER.error("bölüm bitmedi", e);
            d.check(name + " bölümü bitti: " + e, false);
        }
    }

    private void stand(Bot bot, double x, double z, float yaw) {
        bot.player.teleportTo(level(), x, Y, z, Set.of(), yaw, 0, true);
        bot.player.setOnGround(true);
    }

    private Mob spawn(EntityType<? extends Mob> type, double x, double z, float yaw) {
        Mob mob = type.create(level(), EntitySpawnReason.COMMAND);
        mob.snapTo(x, Y, z, yaw, 0);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setNoAi(true);
        level().addFreshEntity(mob);
        return mob;
    }

    private static float lost(LivingEntity entity) {
        return entity.getMaxHealth() - entity.getHealth();
    }

    private void use(Bot bot) {
        bot.player.gameMode.useItem(bot.player, level(), bot.player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    private static int count(Bot bot, Item item) {
        int count = 0;
        for (int i = 0; i < bot.player.getInventory().getContainerSize(); i++) {
            if (bot.player.getInventory().getItem(i).is(item)) {
                count += bot.player.getInventory().getItem(i).getCount();
            }
        }
        return count;
    }

    private int dropped(Item item) {
        return level().getEntitiesOfClass(ItemEntity.class, new AABB(new BlockPos(0, Y, 0)).inflate(40)).stream().filter(entity -> entity.getItem().is(item)).mapToInt(entity -> entity.getItem().getCount()).sum();
    }

    private void gun(Bot bot, Gun gun, GunState state) {
        ItemStack stack = new ItemStack(ModItems.gun(gun));
        GunItem.setState(stack, state);
        bot.player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private static GunState held(Bot bot) {
        return GunItem.state(bot.player.getMainHandItem());
    }

    // --- Silahlar

    private void lever() throws Exception {
        Item ball = ModItems.ammo(Ammo.HEAVY);
        Item ap = ModItems.ammo(Ammo.HEAVY, Round.AP);
        d.run(() -> {
            gun(a, Gun.LK30, GunState.emptyFor(Gun.LK30));
            a.player.getInventory().setItem(5, new ItemStack(ball, 4));
            Guns.get().reload(a.player);
        });
        d.ticks(Gun.LK30.shellReloadTicks() * 2 + 2);
        int some = d.get(() -> held(a).totalRounds());
        d.check("kollu tüfek mermileri tek tek alır: " + some, some == 2);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(3);
        d.check("doldururken ateş eder ve doldurma kesilir", () -> held(a).totalRounds() == some - 1);
        d.ticks(30);
        d.run(() -> Guns.get().reload(a.player));
        d.ticks(Gun.LK30.shellReloadTicks() * 6);
        d.check("çantadaki kadar dolar", () -> held(a).totalRounds() == 3 && count(a, ball) == 0);
        d.run(() -> {
            a.player.getInventory().setItem(6, new ItemStack(ap, 20));
            Guns.get().cycleRound(a.player);
        });
        d.ticks(Gun.LK30.shellReloadTicks() * (Gun.LK30.clip() + 2));
        d.check("çeşit değişince eski mermi çantaya döner, tüp yenisiyle dolar", () -> held(a).round() == Round.AP && held(a).totalRounds() == Gun.LK30.clip()
                && count(a, ball) == 3 && count(a, ap) == 20 - Gun.LK30.clip());
        d.run(() -> {
            // İstenen çeşit yarıda biterse başka çeşide geçip tüpü boşaltmaz.
            gun(a, Gun.LK30, GunState.emptyFor(Gun.LK30));
            a.player.getInventory().clearContent();
            gun(a, Gun.LK30, GunState.emptyFor(Gun.LK30));
            a.player.getInventory().setItem(5, new ItemStack(ball, 2));
            a.player.getInventory().setItem(6, new ItemStack(ap, 20));
            Guns.get().reload(a.player);
        });
        d.ticks(Gun.LK30.shellReloadTicks() * (Gun.LK30.clip() + 2));
        d.check("biten çeşitte durur", () -> held(a).round() == Round.BALL && held(a).totalRounds() == 2 && count(a, ap) == 20);
    }

    private void revolver() throws Exception {
        d.run(() -> {
            gun(a, Gun.RV44, GunState.emptyFor(Gun.RV44));
            a.player.getInventory().setItem(5, new ItemStack(ModItems.ammo(Ammo.HEAVY), 30));
            Guns.get().reload(a.player);
        });
        d.ticks(Gun.RV44.emptyReloadTicks() + 3);
        d.check("toplu tabanca altı mermiyle dolar", () -> held(a).totalRounds() == 6 && count(a, ModItems.ammo(Ammo.HEAVY)) == 24);
        d.run(() -> {
            a.player.getInventory().setItem(7, new ItemStack(ModItems.attachment("extended")));
            a.player.getInventory().setItem(8, new ItemStack(ModItems.attachment("suppressor")));
            Guns.get().refit(a.player, 2, Mag.EXTENDED.ordinal());
            Guns.get().refit(a.player, 1, Muzzle.SUPPRESSOR.ordinal());
        });
        d.check("toplu tabancaya şarjör ve susturucu takılmaz", () -> held(a).mag() == Mag.STANDARD && held(a).muzzle() == Muzzle.NONE && count(a, ModItems.attachment("extended")) == 1);
        d.run(() -> {
            gun(a, Gun.FS45, GunState.defaultFor(Gun.FS45));
            Guns.get().refit(a.player, 1, Muzzle.NONE.ordinal());
            Guns.get().refit(a.player, 1, Muzzle.COMPENSATOR.ordinal());
        });
        d.check("sessiz tüfeğin susturucusu çıkmaz, çantaya eklenti doğmaz", () -> held(a).suppressed() && held(a).heardFrom() == 48 && count(a, ModItems.attachment("suppressor")) == 1);
        d.run(() -> a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.gun(Gun.FS45))));
        d.check("kaydı olmayan sessiz tüfek de susturuculudur", () -> held(a).suppressed());
    }

    private void launcher() throws Exception {
        List<Mob> golems = new ArrayList<>();
        d.run(() -> {
            golems.add(spawn(EntityTypes.IRON_GOLEM, 20.5, 0.5, 90));
            golems.add(spawn(EntityTypes.IRON_GOLEM, 20.5, 4, 90));
            golems.add(spawn(EntityTypes.IRON_GOLEM, 20.5, 7.5, 90));
            gun(a, Gun.BL40, GunState.defaultFor(Gun.BL40));
            a.player.getInventory().setItem(5, new ItemStack(ModItems.ammo(Ammo.GRENADE), 3));
            a.player.setXRot(-3);
            Guns.get().shoot(a.player);
        });
        d.ticks(30);
        List<Float> hurt = d.get(() -> golems.stream().map(FieldRun::lost).toList());
        d.note("ölçüm 40 mm bomba, isabet, 3 ve 7 blok yanı: " + hurt);
        d.check("bomba değdiğinde patlar, uzaklaştıkça az vurur", hurt.get(0) > 15 && hurt.get(1) > 0 && hurt.get(1) < hurt.get(0) && hurt.get(2) == 0);
        d.check("bomba blok kırmaz", () -> !level().getBlockState(new BlockPos(20, Y - 1, 0)).isAir());
        d.ticks(Gun.BL40.emptyReloadTicks() + 30);
        d.run(() -> Guns.get().reload(a.player));
        d.ticks(Gun.BL40.emptyReloadTicks() + 5);
        d.check("bomba atar tek bomba alır", () -> held(a).totalRounds() == 1 && count(a, ModItems.ammo(Ammo.GRENADE)) == 2);
    }

    private void knife() throws Exception {
        List<Mob> golems = new ArrayList<>();
        d.run(() -> {
            // Biri oyuncuya bakar, ötekinin sırtı dönüktür.
            golems.add(spawn(EntityTypes.IRON_GOLEM, 2.2, 0.5, 90));
            golems.add(spawn(EntityTypes.IRON_GOLEM, 0.5, 2.4, 0));
            a.hold(ModItems.COMBAT_KNIFE.get());
        });
        d.ticks(30);
        d.run(() -> a.player.attack(golems.get(0)));
        d.ticks(30);
        d.run(() -> a.player.attack(golems.get(1)));
        d.ticks(2);
        float front = d.get(() -> lost(golems.get(0)));
        float back = d.get(() -> lost(golems.get(1)));
        d.check("bıçak önden " + front + ", arkadan " + back, front >= 4 && Math.abs(back - front - 6) < 0.6);
        d.check("bıçak yıpranır", () -> a.player.getMainHandItem().getDamageValue() == 2);
    }

    // --- Eşyalar

    private void medicine() throws Exception {
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MEDKIT.get(), 2));
            use(a);
        });
        d.ticks(90);
        d.check("canı dolu olanda çanta harcanmaz", () -> a.player.getMainHandItem().getCount() == 2);
        d.run(() -> {
            a.player.setHealth(6);
            ModEffects.wound(a.player, 8);
            use(a);
        });
        d.ticks(40);
        d.check("çanta yarıda iyileştirmez", () -> a.player.getHealth() <= 6 && a.player.hasEffect(ModEffects.BLEEDING));
        d.ticks(50);
        float health = d.get(() -> a.player.getHealth());
        d.check("çanta beş kalp verir, kanamayı durdurur, bir tane harcanır: " + health, health > 11 && health <= 16 && d.get(() -> !a.player.hasEffect(ModEffects.BLEEDING) && a.player.getMainHandItem().getCount() == 1));
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ADRENALINE.get(), 3));
            use(a);
        });
        d.ticks(25);
        d.check("iğne hız ve yenilenme verir", () -> a.player.hasEffect(MobEffects.SPEED) && a.player.hasEffect(MobEffects.REGENERATION) && a.player.getMainHandItem().getCount() == 2);
        d.run(() -> use(a));
        d.ticks(25);
        d.check("iğne arka arkaya vurulmaz", () -> a.player.getMainHandItem().getCount() == 2);
    }

    private void goggles() throws Exception {
        d.run(() -> {
            a.wear(ModItems.NIGHT_GOGGLES.get(), EquipmentSlot.HEAD);
            Gear.goggles(a.player);
        });
        d.check("kızıltaş yokken gözlük açılmaz", () -> !Worn.on(a.player.getItemBySlot(EquipmentSlot.HEAD)));
        d.run(() -> {
            a.player.getInventory().setItem(5, new ItemStack(Items.REDSTONE, 2));
            Gear.goggles(a.player);
        });
        d.check("gözlük bir kızıltaşla açılır", () -> Worn.on(a.player.getItemBySlot(EquipmentSlot.HEAD)) && count(a, Items.REDSTONE) == 1);
        d.ticks(65);
        int left = d.get(() -> GearItem.charge(a.player.getItemBySlot(EquipmentSlot.HEAD)));
        d.check("pil saniyede bir azalır: " + left, left >= GearItem.CHARGE - 4 && left <= GearItem.CHARGE - 2);
        d.run(() -> {
            ItemStack goggles = a.player.getItemBySlot(EquipmentSlot.HEAD);
            a.player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            a.player.getInventory().setItem(6, goggles);
        });
        d.ticks(5);
        d.check("çıkarılan gözlük kapanır", () -> !Worn.on(a.player.getInventory().getItem(6)));

        float[] burnt = new float[2];
        for (int i = 0; i < 2; i++) {
            boolean masked = i == 1;
            d.run(() -> {
                a.player.clearFire();
                a.player.setHealth(20);
                a.vulnerable();
                a.player.setItemSlot(EquipmentSlot.HEAD, masked ? new ItemStack(ModItems.GAS_MASK.get()) : ItemStack.EMPTY);
                BombEntity fire = BombEntity.toss(level(), b.player, Bomb.MOLOTOV);
                fire.setPos(0.5, Y + 0.3, 1.5);
                fire.setDeltaMovement(new Vec3(0, -0.3, 0));
            });
            d.ticks(60);
            burnt[i] = d.get(() -> 20 - a.player.getHealth());
            d.run(() -> level().getEntitiesOfClass(BombEntity.class, new AABB(a.player.blockPosition()).inflate(20)).forEach(BombEntity::discard));
            d.ticks(80);
        }
        d.check("maske molotofun hasarını azaltır: " + burnt[0] + " yerine " + burnt[1], burnt[0] > 0 && burnt[1] < burnt[0]);
    }

    private void camouflage() throws Exception {
        Mob zombie = d.get(() -> spawn(EntityTypes.ZOMBIE, 14.5, 0.5, 90));
        d.ticks(5);
        double bare = d.get(() -> a.player.getVisibilityPercent(level(), zombie));
        d.run(() -> {
            a.wear(ModItems.CAMO.get(0).get(), EquipmentSlot.HEAD);
            a.wear(ModItems.CAMO.get(1).get(), EquipmentSlot.CHEST);
            a.wear(ModItems.CAMO.get(2).get(), EquipmentSlot.LEGS);
        });
        d.ticks(5);
        double hidden = d.get(() -> a.player.getVisibilityPercent(level(), zombie));
        d.check("kamuflaj duran oyuncunun görünürlüğünü üçte bire indirir: " + bare + " yerine " + hidden, Math.abs(hidden - bare * 0.35) < 0.03);
    }

    private void vest() throws Exception {
        d.run(() -> {
            ItemStack vest = new ItemStack(ModItems.AMMO_VEST.get());
            a.player.setItemInHand(InteractionHand.MAIN_HAND, vest);
            use(a);
        });
        d.check("sağ tık yeleği giydirir", () -> a.player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof AmmoVestItem && a.player.getMainHandItem().isEmpty());
        d.run(() -> {
            AmmoVestItem.openWorn(a.player);
            a.player.containerMenu.getSlot(17).set(new ItemStack(ModItems.ammo(Ammo.NATO_556), 40));
        });
        d.check("yelek 18 gözdür, yalnız mermi alır", () -> AmmoBoxItem.contents(a.player.getItemBySlot(EquipmentSlot.CHEST)).size() == 18
                && AmmoBoxItem.contents(a.player.getItemBySlot(EquipmentSlot.CHEST)).get(17).getCount() == 40 && !a.player.containerMenu.getSlot(0).mayPlace(new ItemStack(Items.DIRT)));
        d.run(() -> {
            a.player.closeContainer();
            gun(a, Gun.TK4, GunState.emptyFor(Gun.TK4));
            Guns.get().reload(a.player);
        });
        int quick = d.get(() -> AmmoVestItem.quick(a.player, Gun.TK4.emptyReloadTicks()));
        d.ticks(quick + 2);
        d.check("silah giyilen yelekten ve daha çabuk dolar: " + quick + " tick", quick < Gun.TK4.emptyReloadTicks() && d.get(() -> held(a).totalRounds() == 30
                && AmmoBoxItem.contents(a.player.getItemBySlot(EquipmentSlot.CHEST)).get(17).getCount() == 10));
        d.run(() -> {
            // Yelek ekranı açıkken giyilen yelek kapılırsa ekran kapanır.
            AmmoVestItem.openWorn(a.player);
            a.player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        });
        d.ticks(3);
        d.check("çıkarılan yeleğin ekranı kapanır", () -> a.player.containerMenu == a.player.inventoryMenu);
    }

    private void parachute() throws Exception {
        d.run(() -> {
            a.wear(ModItems.PARACHUTE.get(), EquipmentSlot.CHEST);
            Gear.parachute(a.player);
        });
        d.check("yerdeyken paraşüt açılmaz", () -> !Gear.gliding(a.player));
        d.run(() -> {
            a.player.teleportTo(level(), 0.5, Y + 40, 0.5, Set.of(), -90, 0, true);
            a.player.setOnGround(false);
            Gear.parachute(a.player);
        });
        d.check("havada açılır", () -> Gear.gliding(a.player));
        d.run(() -> {
            a.player.fallDistance = 40;
            a.player.causeFallDamage(40, 1, a.player.damageSources().fall());
        });
        d.check("açık paraşütle inen yaralanmaz", () -> a.player.getHealth() == 20);
        d.run(() -> stand(a, 0.5, 0.5, -90));
        d.ticks(4);
        d.check("yere inince toplanır ve bir kez yıpranır", () -> !Gear.gliding(a.player) && a.player.getItemBySlot(EquipmentSlot.CHEST).getDamageValue() == 1);
        d.run(() -> a.player.causeFallDamage(12, 1, a.player.damageSources().fall()));
        d.check("kapalı paraşüt düşüşü kesmez", () -> a.player.getHealth() < 20);
    }

    private void care() throws Exception {
        d.run(() -> {
            gun(a, Gun.TK4, GunState.defaultFor(Gun.TK4).withFired(Gun.TK4.life()));
            ItemStack worn = a.player.getMainHandItem().copy();
            a.player.getInventory().setItem(4, worn);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.REPAIR_KIT.get(), 2));
            use(a);
        });
        d.ticks(70);
        d.check("onarım seti çantadaki silahı üçte bir onarır", () -> GunItem.state(a.player.getInventory().getItem(4)).fired() == 2000 && a.player.getMainHandItem().getCount() == 1);
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.paint(Paint.GOLD)));
            ItemStack gun = new ItemStack(ModItems.gun(Gun.BARON));
            GunItem.setState(gun, GunState.defaultFor(Gun.BARON).withFired(7));
            a.player.setItemInHand(InteractionHand.OFF_HAND, gun);
            use(a);
        });
        d.check("boya öteki eldeki silaha sürülür, durumu değişmez", () -> GunItem.paint(a.player.getOffhandItem()) == Paint.GOLD && GunItem.state(a.player.getOffhandItem()).fired() == 7
                && a.player.getMainHandItem().getDamageValue() == 1);
        d.run(() -> use(a));
        d.check("aynı boya ikinci kez harcanmaz", () -> a.player.getMainHandItem().getDamageValue() == 1);
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.paint(Paint.NONE)));
            use(a);
        });
        d.check("sökücü boyayı çıkarır", () -> GunItem.paint(a.player.getOffhandItem()) == Paint.NONE);
    }

    // --- Yere konanlar

    private void sandbag() throws Exception {
        float[] through = new float[1];
        Mob golem = d.get(() -> {
            Mob made = spawn(EntityTypes.IRON_GOLEM, 8.5, 0.5, 90);
            for (int y = 0; y < 3; y++) {
                level().setBlockAndUpdate(new BlockPos(5, Y + y, 0), ModBlocks.SANDBAG.get().defaultBlockState().setValue(com.cayadev.barrelworks.block.SandbagBlock.AXIS, Direction.Axis.Z));
            }
            gun(a, Gun.KX338, GunState.defaultFor(Gun.KX338).withRound(Round.AP));
            Guns.get().setAds(a.player, true);
            return made;
        });
        d.ticks(15);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(3);
        through[0] = d.get(() -> lost(golem));
        d.check("kum torbası en ağır delici mermiyi durdurur", through[0] == 0);
        d.run(() -> {
            level().removeBlock(new BlockPos(5, Y + 1, 0), false);
            level().removeBlock(new BlockPos(5, Y + 2, 0), false);
        });
        d.ticks(60);
        d.run(() -> Guns.get().shoot(a.player));
        d.ticks(3);
        d.check("torba kalkınca aynı mermi vurur", () -> lost(golem) > 0);
        d.run(() -> {
            Guns.get().setAds(a.player, false);
            a.player.setXRot(0);
        });
        d.check("elden konan torba oyuncunun önüne enine durur", () -> a.places(ModBlocks.SANDBAG.get().asItem(), new BlockPos(2, Y, 3))
                && level().getBlockState(new BlockPos(2, Y, 3)).getValue(com.cayadev.barrelworks.block.SandbagBlock.AXIS) == Direction.Axis.Z);
    }

    private void wire() throws Exception {
        BlockPos at = new BlockPos(4, Y, 0);
        d.run(() -> {
            level().setBlockAndUpdate(at, ModBlocks.BARBED_WIRE.get().defaultBlockState());
            Mob cow = spawn(EntityTypes.COW, 4.5, 0.5, 90);
            cow.setNoAi(false);
            cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(40);
            cow.setHealth(40);
        });
        float[] hurt = new float[1];
        for (int i = 0; i < 80; i++) {
            int step = i / 2;
            d.run(() -> level().getEntitiesOfClass(net.minecraft.world.entity.animal.cow.Cow.class, new AABB(at).inflate(6)).forEach(cow -> {
                cow.setDeltaMovement(step % 2 == 0 ? 0.4 : -0.4, cow.getDeltaMovement().y, 0);
                hurt[0] = lost(cow);
            }));
            d.ticks(1);
        }
        d.check("tel kımıldayanı yaralar: " + hurt[0], hurt[0] >= 2 && hurt[0] <= 9);
        d.run(() -> level().removeBlock(at.below(), false));
        d.ticks(2);
        d.check("altı boşalan tel düşer", () -> level().getBlockState(at).isAir());
    }

    private void mine() throws Exception {
        BlockPos at = new BlockPos(6, Y, 0);
        d.run(() -> {
            level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            a.at(4, Y, 0);
        });
        boolean put = d.get(() -> a.places(ModBlocks.LANDMINE.get().asItem(), at));
        d.check("mayın konur", put);
        d.run(() -> spawn(EntityTypes.IRON_GOLEM, 6.5, 0.5, 90));
        d.ticks(LandmineEntity.ARMING - 15);
        d.check("kurulmadan patlamaz", () -> level().getBlockState(at).is(ModBlocks.LANDMINE.get()));
        d.ticks(30);
        float hurt = d.get(() -> level().getEntitiesOfClass(net.minecraft.world.entity.animal.golem.IronGolem.class, new AABB(at).inflate(4)).stream().map(FieldRun::lost).findFirst().orElse(-1F));
        d.check("kurulunca üstündekinde patlar: " + hurt, hurt > 12 && d.get(() -> level().getBlockState(at).isAir() && !level().getBlockState(at.below()).isAir()));

        d.run(() -> {
            level().getEntitiesOfClass(Mob.class, new AABB(at).inflate(10)).forEach(Mob::discard);
            a.player.setHealth(20);
            a.places(ModBlocks.LANDMINE.get().asItem(), at);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        d.ticks(LandmineEntity.ARMING + 5);
        d.run(() -> a.at(6, Y, 0));
        d.ticks(15);
        d.check("sahibi basınca patlamaz", () -> level().getBlockState(at).is(ModBlocks.LANDMINE.get()) && a.player.getHealth() == 20);
        d.run(() -> {
            a.at(4, Y, 0);
            a.player.getInventory().clearContent();
            a.player.setShiftKeyDown(true);
            a.use(at, Direction.UP);
            a.player.setShiftKeyDown(false);
        });
        d.check("sahibi eğilip sağ tıkla geri alır", () -> level().getBlockState(at).isAir() && count(a, ModBlocks.LANDMINE.get().asItem()) == 1);

        d.run(() -> a.places(ModBlocks.LANDMINE.get().asItem(), at));
        d.ticks(LandmineEntity.ARMING + 5);
        d.run(() -> {
            b.player.setHealth(20);
            b.at(7, Y, 0);
            b.breaks(at);
        });
        d.ticks(5);
        d.check("yabancı söküp alamaz, elinde patlar", () -> level().getBlockState(at).isAir() && b.player.getHealth() < 12 && dropped(ModBlocks.LANDMINE.get().asItem()) == 0);

        d.run(() -> {
            if (b.player.isDeadOrDying()) {
                b.respawn();
                b.player.setGameMode(GameType.SURVIVAL);
            }
            b.player.setHealth(20);
            b.at(24, Y, -6);
            for (int i = 0; i < 3; i++) {
                a.places(ModBlocks.LANDMINE.get().asItem(), at.offset(0, 0, i * 2));
            }
            a.at(30, Y, 0);
        });
        d.ticks(LandmineEntity.ARMING + 5);
        d.run(() -> spawn(EntityTypes.IRON_GOLEM, 6.5, 0.5, 90));
        d.ticks(30);
        d.check("yan yana mayınlar sırayla patlar", () -> level().getBlockState(at).isAir() && level().getBlockState(at.offset(0, 0, 2)).isAir() && level().getBlockState(at.offset(0, 0, 4)).isAir());

        d.run(() -> {
            GunRange.platform(level());
            level().getEntitiesOfClass(Mob.class, new AABB(at).inflate(10)).forEach(Mob::discard);
            a.at(4, Y, 1);
            a.places(ModBlocks.LANDMINE.get().asItem(), at);
            a.places(ModBlocks.LANDMINE.get().asItem(), at.offset(0, 0, 2));
            level().setBlockAndUpdate(at.offset(0, 0, 1), Blocks.STONE.defaultBlockState());
            a.at(30, Y, 0);
            BombEntity frag = BombEntity.toss(level(), a.player, Bomb.FRAG);
            frag.setPos(at.getX() + 0.5, Y + 0.6, -0.8);
            frag.setDeltaMovement(Vec3.ZERO);
        });
        d.ticks(80);
        d.check("parça bombası yanındaki mayını patlatır, duvarın arkasındakini patlatmaz", () -> level().getBlockState(at).isAir() && level().getBlockState(at.offset(0, 0, 2)).is(ModBlocks.LANDMINE.get()));
    }

    private void charge() throws Exception {
        BlockPos wall = new BlockPos(6, Y, 0);
        BlockPos at = wall.west();
        d.run(() -> {
            level().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
            a.at(3, Y, 0);
            a.hold(ModBlocks.REMOTE_CHARGE.get().asItem());
            a.use(wall, Direction.WEST);
            a.hold(ModBlocks.REMOTE_CHARGE.get().asItem());
            a.use(new BlockPos(3, Y - 1, 4), Direction.UP);
        });
        d.check("patlayıcı duvara ve yere yapışır", () -> level().getBlockState(at).is(ModBlocks.REMOTE_CHARGE.get()) && level().getBlockState(new BlockPos(3, Y, 4)).is(ModBlocks.REMOTE_CHARGE.get()));
        d.run(() -> {
            spawn(EntityTypes.IRON_GOLEM, 5.5, 2.5, 90);
            b.at(3, Y, 7);
            b.hold(ModItems.DETONATOR.get());
            use(b);
        });
        d.ticks(30);
        d.check("başkasının kumandası patlatmaz", () -> level().getBlockState(at).is(ModBlocks.REMOTE_CHARGE.get()));
        d.run(() -> {
            a.at(30, Y, 0);
            a.hold(ModItems.DETONATOR.get());
            use(a);
        });
        d.check("kumandaya basınca hemen değil, bipten sonra patlar", () -> level().getBlockState(at).is(ModBlocks.REMOTE_CHARGE.get()));
        d.ticks(30);
        float hurt = d.get(() -> level().getEntitiesOfClass(net.minecraft.world.entity.animal.golem.IronGolem.class, new AABB(at).inflate(6)).stream().map(FieldRun::lost).findFirst().orElse(-1F));
        d.check("iki patlayıcı da patlar, duvar kırılmaz: " + hurt, hurt > 15 && d.get(() -> level().getBlockState(at).isAir() && level().getBlockState(new BlockPos(3, Y, 4)).isAir()
                && level().getBlockState(wall).is(Blocks.STONE)));
        d.run(() -> {
            BarrelworksConfig.EXPLOSIVES_BREAK_BLOCKS.set(true);
            a.at(3, Y, 0);
            a.hold(ModBlocks.REMOTE_CHARGE.get().asItem());
            a.use(wall, Direction.WEST);
            a.at(30, Y, 0);
            a.player.getCooldowns().removeCooldown(BuiltInRegistries.ITEM.getKey(ModItems.DETONATOR.get()));
            a.hold(ModItems.DETONATOR.get());
            use(a);
        });
        d.ticks(30);
        d.check("ayarı açılınca blok kırar", () -> level().getBlockState(wall).isAir());
        d.run(() -> {
            BarrelworksConfig.EXPLOSIVES_BREAK_BLOCKS.set(false);
            GunRange.platform(level());
            level().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
            a.at(3, Y, 0);
            a.hold(ModBlocks.REMOTE_CHARGE.get().asItem());
            a.use(wall, Direction.WEST);
            level().removeBlock(wall, false);
        });
        d.ticks(3);
        d.check("dayandığı duvar gidince düşer, patlamaz", () -> level().getBlockState(at).isAir() && dropped(ModBlocks.REMOTE_CHARGE.get().asItem()) == 1);
    }

    private void storage() throws Exception {
        BlockPos rack = new BlockPos(3, Y, 0);
        BlockPos crate = new BlockPos(3, Y, 3);
        d.run(() -> {
            level().setBlockAndUpdate(rack, ModBlocks.GUN_RACK.get().defaultBlockState().setValue(com.cayadev.barrelworks.world.GunRackBlock.FACING, Direction.WEST));
            gun(a, Gun.KZ47, GunState.defaultFor(Gun.KZ47).withFired(55));
            GunItem.setPaint(a.player.getMainHandItem(), Paint.SNOW);
            a.use(rack, Direction.WEST);
        });
        d.check("silah rafa boyası ve durumuyla girer", () -> a.player.getMainHandItem().isEmpty() && level().getBlockEntity(rack) instanceof GunRackEntity held
                && GunItem.state(held.gun(1)).fired() == 55 && GunItem.paint(held.gun(1)) == Paint.SNOW);
        d.run(() -> {
            for (int i = 0; i < 3; i++) {
                gun(a, Gun.NT9, GunState.emptyFor(Gun.NT9));
                a.use(rack, Direction.WEST);
            }
        });
        d.check("raf üç silah alır, dördüncü elde kalır", () -> GunItem.of(a.player.getMainHandItem()) == Gun.NT9);
        d.run(() -> {
            a.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            a.use(rack, Direction.WEST);
        });
        d.check("boş el bakılan silahı alır", () -> GunItem.of(a.player.getMainHandItem()) == Gun.KZ47 && held(a).fired() == 55);
        d.run(() -> {
            a.player.setGameMode(GameType.ADVENTURE);
            a.use(rack, Direction.WEST);
        });
        d.check("macera modundaki oyuncu geri alamayacağı silahı rafa kaptırmaz", () -> GunItem.of(a.player.getMainHandItem()) == Gun.KZ47);
        d.run(() -> {
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.getInventory().clearContent();
            level().destroyBlock(rack, true, a.player);
        });
        d.check("kırılan raf kendisini ve silahlarını düşürür", () -> dropped(ModBlocks.GUN_RACK.get().asItem()) == 1 && dropped(ModItems.gun(Gun.NT9)) == 2);

        d.run(() -> {
            level().setBlockAndUpdate(crate, ModBlocks.AMMO_CRATE.get().defaultBlockState());
            level().setBlockAndUpdate(crate.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
            if (level().getBlockEntity(crate.above()) instanceof net.minecraft.world.Container hopper) {
                hopper.setItem(0, new ItemStack(ModItems.ammo(Ammo.NINE_MM), 5));
                hopper.setItem(1, new ItemStack(Items.DIRT, 5));
            }
            a.at(1, Y, 3);
            a.use(crate, Direction.WEST);
        });
        d.check("sandık açılır, toprak almaz", () -> a.player.containerMenu != a.player.inventoryMenu && !a.player.containerMenu.getSlot(3).mayPlace(new ItemStack(Items.DIRT))
                && a.player.containerMenu.getSlot(3).mayPlace(new ItemStack(ModItems.ammo(Ammo.GRENADE))));
        d.ticks(70);
        d.check("huni yalnız mermiyi doldurur", () -> level().getBlockEntity(crate) instanceof AmmoCrateEntity in && in.getItem(0).getCount() == 5 && in.countItem(Items.DIRT) == 0);
        d.run(() -> {
            a.player.closeContainer();
            level().destroyBlock(crate, true, a.player);
        });
        d.check("kırılan sandık mermisini düşürür", () -> dropped(ModItems.ammo(Ammo.NINE_MM)) == 5 && dropped(ModBlocks.AMMO_CRATE.get().asItem()) == 1);
    }

    // --- Dünya

    private void gunsmith() throws Exception {
        d.check("tezgâh köylünün iş yeridir", () -> ModBlocks.GUN_BENCH.get().getStateDefinition().getPossibleStates().stream().allMatch(state -> PoiTypes.forState(state).isPresent()));
        List<String> bad = d.get(() -> {
            List<String> wrong = new ArrayList<>();
            for (int tier = 1; tier <= 5; tier++) {
                Villager villager = EntityTypes.VILLAGER.create(level(), EntitySpawnReason.COMMAND);
                villager.snapTo(3.5, Y, 0.5, 90, 0);
                level().addFreshEntity(villager);
                villager.setVillagerData(villager.getVillagerData().withProfession(BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(Gunsmith.JOB.get())).withLevel(tier));
                var offers = villager.getOffers();
                if (offers.isEmpty() || offers.stream().anyMatch(offer -> offer.getResult().isEmpty())) {
                    wrong.add("kademe " + tier + ": " + offers.size());
                }
                villager.discard();
            }
            return wrong;
        });
        d.check("silahçının beş kademede de takası var: " + bad, bad.isEmpty());
        d.console("time set day");
        d.run(() -> {
            level().setBlockAndUpdate(new BlockPos(5, Y, 0), ModBlocks.GUN_BENCH.get().defaultBlockState());
            Villager villager = EntityTypes.VILLAGER.create(level(), EntitySpawnReason.COMMAND);
            villager.snapTo(3.5, Y, 0.5, 90, 0);
            level().addFreshEntity(villager);
        });
        boolean hired = false;
        for (int i = 0; i < 40 && !hired; i++) {
            d.ticks(20);
            hired = d.get(() -> level().getEntitiesOfClass(Villager.class, new AABB(new BlockPos(5, Y, 0)).inflate(24)).stream()
                    .anyMatch(villager -> villager.getVillagerData().profession().value() == Gunsmith.JOB.get()));
        }
        d.check("işsiz köylü tezgâhın başında silahçı olur", hired);
        d.console("time set midnight");
    }

    private void advancements() throws Exception {
        List<String> names = List.of("root", "scrap_gun", "bench", "steel", "first_gun", "tier_two", "tier_three", "collector", "attachment", "special_rounds", "paint", "armor", "full_armor",
                "medkit", "grenades", "defence", "turret", "charge", "camouflage", "parachute", "goggles");
        List<String> missing = d.get(() -> names.stream().filter(name -> d.server.getAdvancements().get(id(name)) == null).toList());
        d.check("bütün gelişimler yüklenir: " + missing, missing.isEmpty());
        d.run(() -> {
            b.player.getInventory().add(new ItemStack(ModItems.gun(Gun.LK30)));
            b.player.getInventory().add(new ItemStack(ModItems.CAMO.get(0).get()));
        });
        d.ticks(5);
        d.check("silah alınca gelişim gelir, eksik kamuflaj gelmez", () -> done("first_gun") && !done("camouflage") && !done("collector"));
        d.run(() -> {
            b.player.getInventory().add(new ItemStack(ModItems.CAMO.get(1).get()));
            b.player.getInventory().add(new ItemStack(ModItems.CAMO.get(2).get()));
        });
        d.ticks(5);
        d.check("takım tamamlanınca gelir", () -> done("camouflage"));
    }

    private static Identifier id(String name) {
        return Barrelworks.id(name);
    }

    private boolean done(String name) {
        return b.player.getAdvancements().getOrStartProgress(d.server.getAdvancements().get(id(name))).isDone();
    }

    private void disabled() throws Exception {
        d.run(() -> {
            BarrelworksConfig.DISABLED_ITEMS.set(List.of("landmine", "medkit", "parachute", "camo_jacket"));
            a.player.setHealth(5);
            a.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MEDKIT.get()));
            use(a);
        });
        d.ticks(90);
        d.check("kapatılan eşya kullanılmaz", () -> a.player.getHealth() == 5 && a.player.getMainHandItem().getCount() == 1);
        d.check("kapatılan mayın konmaz", () -> !a.places(ModBlocks.LANDMINE.get().asItem(), new BlockPos(4, Y, 0)));
        d.check("kapatılan eşya tezgâhta üretilmez", () -> !Workbench.allowed(Bench.get("medkit")) && Workbench.allowed(Bench.get("bandage")));
        d.check("kapalı değilken her tarif üretilir", () -> {
            BarrelworksConfig.DISABLED_ITEMS.set(List.of());
            return Bench.all().stream().allMatch(Workbench::allowed);
        });
    }
}
