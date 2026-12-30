package com.cayadev.barrelworks.itest;

import static com.cayadev.barrelworks.itest.ClientItest.get;
import static com.cayadev.barrelworks.itest.ClientItest.mc;
import static com.cayadev.barrelworks.itest.ClientItest.waitFor;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.client.GearView;
import com.cayadev.barrelworks.client.GuideScreen;
import com.cayadev.barrelworks.client.jei.BenchCategory;
import com.cayadev.barrelworks.client.jei.BenchJei;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.item.Gear;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.Worn;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 0.7.0 eklerinin gerçek istemci resimleri: giyilenler, el eşyaları, yere konanlar, rehber, köylü, renkler. */
final class FieldShots {
    private final ClientItest c;

    FieldShots(ClientItest c) {
        this.c = c;
    }

    void run() throws Exception {
        c.command("kill @e[type=barrelworks:target_dummy]");
        recipes();
        guide();
        paints();
        hands();
        binoculars();
        worn();
        goggles();
        parachute();
        placed();
        rack();
        crate();
        villager();
    }

    private void shot(String name) throws Exception {
        c.report.check("resim tam: " + name, c.shoot(name) == 0);
    }

    private void at(double x, double y, double z, float yaw, float pitch) throws Exception {
        c.command("tp @s " + x + " " + y + " " + z + " " + yaw + " " + pitch);
        Thread.sleep(700);
    }

    private void hold(ItemStack stack) throws Exception {
        c.put(0, stack);
        get(() -> {
            mc().player.getInventory().setSelectedSlot(0);
            return null;
        });
        Thread.sleep(500);
    }

    private void camera(CameraType type) throws Exception {
        get(() -> {
            mc().options.setCameraType(type);
            return null;
        });
        Thread.sleep(300);
    }

    private void wear(String slot, Item item) throws Exception {
        String id = item == null ? "minecraft:air" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();
        c.command("item replace entity @s armor." + slot + " with " + id);
        Thread.sleep(400);
    }

    /** Tezgâhın bütün tarifleri JEI'de de görünür. */
    private void recipes() throws Exception {
        waitFor("JEI", 30, () -> BenchJei.runtime() != null);
        long count = get(() -> BenchJei.runtime().getRecipeManager().createRecipeLookup(BenchCategory.TYPE).get().count());
        c.report.check("JEI bütün tezgâh tariflerini bilir: " + count, count == Bench.all().size());
        get(() -> {
            BenchJei.runtime().getRecipesGui().showTypes(java.util.List.of(BenchCategory.TYPE));
            return null;
        });
        Thread.sleep(1200);
        shot("jei-tezgah");
        c.close();
    }

    private void guide() throws Exception {
        hold(new ItemStack(ModItems.FIELD_GUIDE.get()));
        shot("elde-rehber");
        get(() -> {
            MultiPlayerGameMode mode = mc().gameMode;
            mode.useItem(mc().player, InteractionHand.MAIN_HAND);
            return null;
        });
        waitFor("rehber", 5, () -> mc().gui.screen() instanceof GuideScreen);
        for (String topic : new String[] {"start", "bench", "guns", "ammo", "parts", "care", "armour", "medical", "worn", "tools", "grenades", "field", "world", "keys"}) {
            get(() -> {
                int[] at = ((GuideScreen) mc().gui.screen()).spot(topic);
                return mc().gui.screen().mouseClicked(new MouseButtonEvent(at[0], at[1], new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
            });
            Thread.sleep(250);
            shot("rehber-" + topic);
        }
        c.close();
    }

    private void paints() throws Exception {
        at(0.5, 150, 0.5, -90, 4);
        for (Paint paint : Paint.values()) {
            ItemStack gun = GunItem.full(Gun.KZ47);
            GunItem.setPaint(gun, paint);
            hold(gun);
            Thread.sleep(700);
            shot("boya-" + paint.key());
        }
    }

    private void hands() throws Exception {
        Item[] items = {ModItems.COMBAT_KNIFE.get(), ModItems.MEDKIT.get(), ModItems.ADRENALINE.get(), ModItems.REPAIR_KIT.get(), ModItems.DETONATOR.get(), ModItems.BINOCULARS.get(), ModItems.paint(Paint.GOLD)};
        for (Item item : items) {
            hold(new ItemStack(item));
            Thread.sleep(500);
            String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();
            shot("elde-" + name);
            c.look(140.7F, 12);
            shot("disaridan-" + name);
            c.look(-90, 4);
        }
    }

    private void binoculars() throws Exception {
        c.command("summon minecraft:cow 24.5 150 0.5 {NoAI:1b,Silent:1b,Tags:[\"deneme\"]}");
        at(0.5, 150, 0.5, -90, 1);
        hold(new ItemStack(ModItems.BINOCULARS.get()));
        c.key(mc().options.keyUse, true);
        Thread.sleep(1500);
        double range = get(GearView::range);
        shot("el-durbunu");
        c.key(mc().options.keyUse, false);
        c.report.check("dürbün uzaklığı doğru ölçer: " + range, range > 21 && range < 25);
        c.command("kill @e[tag=deneme]");
        hold(ItemStack.EMPTY);
    }

    private void worn() throws Exception {
        camera(CameraType.THIRD_PERSON_FRONT);
        at(0.5, 150, 0.5, -60, 8);
        wear("head", ModItems.CAMO.get(0).get());
        wear("chest", ModItems.CAMO.get(1).get());
        wear("legs", ModItems.CAMO.get(2).get());
        Thread.sleep(700);
        shot("giyili-kamuflaj");
        wear("legs", null);
        wear("head", ModItems.GAS_MASK.get());
        wear("chest", ModItems.AMMO_VEST.get());
        Thread.sleep(700);
        shot("giyili-maske-yelek");
        wear("head", ModItems.NIGHT_GOGGLES.get());
        wear("chest", ModItems.PARACHUTE.get());
        Thread.sleep(700);
        shot("giyili-gozluk-parasut");
        camera(CameraType.THIRD_PERSON_BACK);
        shot("giyili-parasut-arka");
        camera(CameraType.FIRST_PERSON);
        wear("head", ModItems.GAS_MASK.get());
        shot("maske-icerden");
        wear("head", null);
        wear("chest", ModItems.AMMO_VEST.get());
        c.press("key.barrelworks.vest");
        waitFor("yelek ekranı", 5, () -> mc().gui.screen() != null);
        Thread.sleep(500);
        shot("yelek-ekrani");
        c.close();
        wear("chest", null);
    }

    private void goggles() throws Exception {
        c.command("time set 18000");
        c.command("summon minecraft:zombie 12 150 1 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"deneme\"]}");
        at(0.5, 150, 0.5, -90, 3);
        hold(GunItem.full(Gun.FS45));
        wear("head", ModItems.NIGHT_GOGGLES.get());
        Thread.sleep(800);
        shot("gece-gozluksuz");
        c.press("key.barrelworks.goggles");
        waitFor("gözlüğün açılması", 5, () -> Worn.on(mc().player.getItemBySlot(EquipmentSlot.HEAD)));
        Thread.sleep(1200);
        shot("gece-gozlukle");
        c.press("key.barrelworks.goggles");
        waitFor("gözlüğün kapanması", 5, () -> !Worn.on(mc().player.getItemBySlot(EquipmentSlot.HEAD)));
        c.report.check("gözlük tuşla açılır kapanır", true);
        wear("head", null);
        c.command("time set 6000");
        c.command("kill @e[tag=deneme]");
        hold(ItemStack.EMPTY);
    }

    private void parachute() throws Exception {
        wear("chest", ModItems.PARACHUTE.get());
        c.command("gamemode survival @s");
        c.command("tp @s 0.5 195 0.5 -90 10");
        Thread.sleep(900);
        c.key(mc().options.keyJump, true);
        waitFor("paraşütün açılması", 5, () -> Gear.gliding(mc().player));
        c.key(mc().options.keyJump, false);
        Thread.sleep(1200);
        double speed = get(() -> mc().player.getDeltaMovement().y);
        c.report.check("paraşütle yavaş iner: " + speed, speed < -0.05 && speed > -0.3);
        camera(CameraType.THIRD_PERSON_BACK);
        Thread.sleep(500);
        shot("parasut-arkadan");
        camera(CameraType.THIRD_PERSON_FRONT);
        shot("parasut-onden");
        camera(CameraType.FIRST_PERSON);
        c.look(-90, -50);
        shot("parasut-icerden");
        // Kubbe yere değene kadar açık kalmalı; erken toplanırsa kısa bir düşüş olur ve can gider.
        double early = 0;
        for (int i = 0; i < 1200 && !get(() -> mc().player.onGround()); i++) {
            early = Math.max(early, get(() -> Gear.gliding(mc().player) ? 0 : mc().player.getY() - 150));
            Thread.sleep(25);
        }
        Thread.sleep(500);
        double health = get(() -> mc().player.getHealth());
        c.report.check("kubbe yere kadar açık kalır, erken toplandığı yükseklik: " + early, early < 0.6);
        c.report.check("inişte can gitmez: " + health, health >= 20);
        c.command("gamemode creative @s");
        wear("chest", null);
    }

    private void placed() throws Exception {
        for (int z = -2; z <= 1; z++) {
            c.command("setblock 4 150 " + z + " barrelworks:sandbag[axis=z]");
        }
        c.command("setblock 4 151 -1 barrelworks:sandbag[axis=z]");
        c.command("setblock 4 151 0 barrelworks:sandbag[axis=z]");
        c.command("fill 7 150 -3 7 150 3 barrelworks:barbed_wire");
        at(0.5, 150, 0.5, -90, 12);
        hold(new ItemStack(ModBlocks.SANDBAG.get()));
        shot("siper");
        c.command("fill 4 150 -3 7 151 3 minecraft:air");
        hold(new ItemStack(ModBlocks.LANDMINE.get()));
        shot("elde-mayin");
        hold(new ItemStack(ModBlocks.REMOTE_CHARGE.get()));
        shot("elde-patlayici");
        c.command("setblock 3 150 0 barrelworks:landmine");
        c.command("setblock 3 150 1 minecraft:stone");
        c.command("setblock 3 150 -1 barrelworks:remote_charge[face=floor]");
        c.command("setblock 2 150 1 barrelworks:remote_charge[face=wall,facing=west]");
        at(1.2, 150, 0.0, -90, 42);
        hold(ItemStack.EMPTY);
        shot("mayin-patlayici");
        c.command("fill 2 150 -3 7 151 3 minecraft:air");
    }

    private void rack() throws Exception {
        c.command("setblock 3 150 0 barrelworks:gun_rack[facing=west]");
        at(1.0, 150, 0.5, -90, 25);
        Gun[] guns = {Gun.LK30, Gun.YS12, Gun.KX338};
        for (int i = 0; i < guns.length; i++) {
            ItemStack gun = GunItem.full(guns[i]);
            if (i == 1) {
                GunItem.setPaint(gun, Paint.DESERT);
            }
            hold(gun);
            use();
            Thread.sleep(500);
        }
        hold(ItemStack.EMPTY);
        at(1.7, 150, 0.5, -90, 34);
        shot("silah-rafi");
        at(2.0, 150, 2.2, -150, 20);
        shot("silah-rafi-yandan");
        c.command("setblock 3 150 0 minecraft:air");
        c.command("kill @e[type=minecraft:item]");
    }

    private void crate() throws Exception {
        c.command("setblock 3 150 0 barrelworks:ammo_crate[facing=west]");
        at(1.0, 150, 0.5, -90, 30);
        hold(ItemStack.EMPTY);
        shot("cephane-sandigi");
        use();
        waitFor("sandık ekranı", 5, () -> mc().gui.screen() != null);
        Thread.sleep(500);
        shot("cephane-sandigi-ekrani");
        c.close();
        c.command("setblock 3 150 0 minecraft:air");
    }

    /** Bakılan bloğa sağ tık. */
    private void use() throws Exception {
        get(() -> {
            if (mc().hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) {
                mc().gameMode.useItemOn(mc().player, InteractionHand.MAIN_HAND, hit);
            }
            return null;
        });
    }

    private void villager() throws Exception {
        String data = "{NoAI:1b,Silent:1b,Tags:[\"deneme\"],Rotation:[90f,0f],VillagerData:{profession:\"barrelworks:gunsmith\",level:3,type:\"minecraft:plains\"}}";
        c.command("summon minecraft:villager 3.5 150 -0.5 " + data);
        at(1.4, 150, 0.4, -125, 6);
        Thread.sleep(700);
        shot("silahci");
        c.command("summon minecraft:zombie_villager 3.5 150 1.6 " + data);
        at(1.2, 150, 0.5, -90, 6);
        Thread.sleep(700);
        shot("silahci-koylu");
        at(1.4, 150, -0.5, -90, 8);
        get(() -> {
            if (mc().hitResult instanceof net.minecraft.world.phys.EntityHitResult hit) {
                mc().gameMode.interact(mc().player, hit.getEntity(), hit, InteractionHand.MAIN_HAND);
            }
            return null;
        });
        waitFor("takas ekranı", 5, () -> mc().gui.screen() != null);
        Thread.sleep(700);
        shot("silahci-takas");
        c.close();
        c.command("tp @e[tag=deneme] 0 -100 0");
        c.command("kill @e[tag=deneme]");
    }
}
