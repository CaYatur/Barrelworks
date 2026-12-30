package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.client.BenchScreen;
import com.cayadev.barrelworks.client.BulletHoleDecals;
import com.cayadev.barrelworks.client.GunRefitScreen;
import com.cayadev.barrelworks.core.Attachment;
import com.cayadev.barrelworks.core.FireMode;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.ModTabs;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ScreenshotEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Gerçek istemci: her silahı ele alır, ateş eder, nişan alır, doldurur; ekranları açar ve resim çeker. */
@Mod(value = "barrelworks_itest", dist = Dist.CLIENT)
public final class ClientItest {
    final Report report = new Report();
    private volatile CompletableFuture<Integer> picture = new CompletableFuture<>();

    public ClientItest() {
        if (!"client".equals(System.getProperty("barrelworks.itest"))) {
            return;
        }
        NeoForge.EVENT_BUS.register(this);
        Thread thread = new Thread(() -> {
            try {
                play();
            } catch (Throwable t) {
                report.broken(t);
                try {
                    shoot("sorun");
                } catch (Exception e) {
                    Barrelworks.LOGGER.error("DENEME resmi alınamadı", e);
                }
            }
            report.write();
            try {
                // Son resmin dosyası arka planda yazılır.
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            Runtime.getRuntime().halt(0);
        }, "istemci-deneme");
        thread.setDaemon(true);
        thread.start();
    }

    private void play() throws Exception {
        waitFor("sunucuya giriş", 120, () -> mc().player != null && mc().level != null && mc().player.isCreative() && mc().player.getY() > 149);
        // Giriş bildirimleri resimlere girmesin.
        Thread.sleep(16000);
        if (System.getProperty("barrelworks.part", "").equals("ozellik")) {
            new FeatureShots(this).run();
            return;
        }
        if (System.getProperty("barrelworks.part", "").equals("saha")) {
            new FieldShots(this).run();
            return;
        }
        if (System.getProperty("barrelworks.part", "").equals("ikisi")) {
            new TogetherShots(this).run();
            return;
        }
        texts();
        inventory();
        for (Gun gun : Gun.values()) {
            gun(gun);
        }
        parts();
        scopes();
        bench();
        armor();
        target();
        survival();
    }

    // --- Yazılar ve eşyalar

    private static List<Item> items() {
        return BuiltInRegistries.ITEM.stream().filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Barrelworks.ID)).toList();
    }

    /** Her eşyanın adı ve açıklaması iki dilde de çevrilmiş olmalı. */
    private void texts() throws Exception {
        for (Item item : items()) {
            String text = get(() -> {
                ItemStack stack = new ItemStack(item);
                StringBuilder all = new StringBuilder();
                stack.getTooltipLines(Item.TooltipContext.of(mc().level), mc().player, TooltipFlag.NORMAL).forEach(line -> all.append(line.getString()).append(" | "));
                return all.toString();
            });
            report.note(text);
            report.check("çevirisi olmayan yazı yok: " + BuiltInRegistries.ITEM.getKey(item), !text.contains("barrelworks.") && !text.contains("%s"));
        }
    }

    void put(int slot, ItemStack stack) throws Exception {
        get(() -> {
            mc().player.getInventory().setItem(slot, stack.copy());
            mc().gameMode.handleCreativeModeItemAdd(stack.copy(), slot < 9 ? 36 + slot : slot);
            return null;
        });
    }

    private void inventory() throws Exception {
        List<Item> all = items();
        for (int i = 0; i < all.size() && i < 27; i++) {
            put(9 + i, new ItemStack(all.get(i)));
        }
        Thread.sleep(800);
        get(() -> {
            tab();
            mc().gui.setScreen(new InventoryScreen(mc().player));
            return null;
        });
        Thread.sleep(800);
        report.check("eşyaların resmi tam", shoot("esyalar") == 0);
        close();
        for (int i = 9; i < 36; i++) {
            put(i, ItemStack.EMPTY);
        }
    }

    /** Yaratıcı menüsü bu modun sekmesinde açılsın. */
    private static void tab() {
        try {
            for (var field : CreativeModeInventoryScreen.class.getDeclaredFields()) {
                if (field.getType() == CreativeModeTab.class) {
                    field.setAccessible(true);
                    field.set(null, ModTabs.MAIN.get());
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    void close() throws Exception {
        get(() -> {
            mc().gui.setScreen(null);
            return null;
        });
        Thread.sleep(300);
    }

    // --- Silahlar

    void key(KeyMapping key, boolean down) throws Exception {
        get(() -> {
            key.setDown(down);
            return null;
        });
    }

    void look(float yaw, float pitch) throws Exception {
        get(() -> {
            mc().player.setYRot(yaw);
            mc().player.setXRot(pitch);
            return null;
        });
        Thread.sleep(200);
    }

    int rounds() throws Exception {
        return get(() -> GunItem.loaded(mc().player.getMainHandItem()));
    }

    /** Kendi tuşuna basılmış gibi. */
    void press(String name) throws Exception {
        get(() -> {
            for (KeyMapping key : mc().options.keyMappings) {
                if (key.getName().equals(name)) {
                    KeyMapping.click(key.getKey());
                }
            }
            return null;
        });
    }

    private void gun(Gun gun) throws Exception {
        String name = gun.key();
        put(0, GunItem.full(gun));
        get(() -> {
            mc().player.getInventory().setSelectedSlot(0);
            return null;
        });
        look(-90, 4);
        Thread.sleep(1200);
        int missing = shoot("elde-" + name);
        key(mc().options.keyUse, true);
        Thread.sleep(900);
        missing += shoot("nisan-" + name);
        key(mc().options.keyUse, false);
        Thread.sleep(400);
        // Duvara veya yere bakıp ateş: kukla devrilmesin, iz görünsün.
        look(-70, gun.isLauncher() ? -20 : 25);
        int before = rounds();
        key(mc().options.keyAttack, true);
        Thread.sleep(180);
        missing += shoot("ates-" + name);
        Thread.sleep(700);
        key(mc().options.keyAttack, false);
        Thread.sleep(500);
        int spent = before - rounds();
        boolean auto = gun.defaultFireMode() == FireMode.AUTO;
        report.note(name + " bir saniyede " + spent + " mermi attı");
        report.check("tetik çalışır: " + name, auto ? spent >= 4 : spent == 1);
        look(-90, 4);
        press("key.barrelworks.reload");
        Thread.sleep(gun.shellByShell() ? 350 : gun.tacticalReloadTicks() * 25);
        missing += shoot("doldurma-" + name);
        Thread.sleep(3800);
        report.check("doldurma tuşu çalışır: " + name, rounds() >= before);
        look(140.7F, 12);
        Thread.sleep(400);
        missing += shoot("disaridan-" + name);
        report.check("eksik doku yok: " + name, missing == 0);
    }

    private void parts() throws Exception {
        put(0, GunItem.full(Gun.TK4));
        Thread.sleep(800);
        press("key.barrelworks.refit");
        waitFor("eklenti ekranı", 5, () -> mc().gui.screen() instanceof GunRefitScreen);
        Thread.sleep(400);
        report.check("eklenti ekranı çizilir", shoot("eklenti-ekrani") == 0);
        int[][] wanted = {{0, Attachment.Optic.HOLO.ordinal()}, {1, Attachment.Muzzle.SUPPRESSOR.ordinal()}, {2, Attachment.Mag.EXTENDED.ordinal()}, {3, Attachment.Underbarrel.LASER_SIGHT.ordinal()}};
        for (int[] part : wanted) {
            get(() -> {
                int[] at = ((GunRefitScreen) mc().gui.screen()).spot(part[0], part[1]);
                return mc().gui.screen().mouseClicked(new MouseButtonEvent(at[0], at[1], new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
            });
            Thread.sleep(400);
        }
        waitFor("eklentilerin takılması", 5, () -> {
            var state = GunItem.state(mc().player.getMainHandItem());
            return state.optic() == Attachment.Optic.HOLO && state.suppressed() && state.mag() == Attachment.Mag.EXTENDED && state.hasLaser();
        });
        report.check("eklentiler düğmeye basınca takılır", true);
        shoot("eklenti-takili");
        close();
        Thread.sleep(500);
        shoot("elde-eklentili");
        key(mc().options.keyUse, true);
        Thread.sleep(900);
        shoot("nisan-eklentili");
        key(mc().options.keyUse, false);
    }

    /** Pilli dürbünler gece, siperden destek ve nefes göstergesi. */
    private void scopes() throws Exception {
        command("time set 18000");
        for (int[] mob : new int[][] {{16, 2}, {24, -1}, {30, 3}}) {
            command("summon minecraft:zombie " + mob[0] + " 150 " + mob[1] + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"deneme\"]}");
        }
        command("summon minecraft:cow 20 150 4 {NoAI:1b,Silent:1b,Tags:[\"deneme\"]}");
        for (Attachment.Optic optic : new Attachment.Optic[] {Attachment.Optic.SCOPE_4X, Attachment.Optic.NIGHT_SCOPE, Attachment.Optic.THERMAL_SCOPE}) {
            put(0, GunItem.full(Gun.KX338));
            put(0, scoped(optic));
            look(-88, 3);
            Thread.sleep(1200);
            key(mc().options.keyUse, true);
            Thread.sleep(2600);
            report.check("dürbün gece çizilir: " + optic.key(), shoot("gece-" + optic.key()) == 0);
            key(mc().options.keyUse, false);
            Thread.sleep(500);
        }
        command("time set 6000");
        Thread.sleep(800);
        key(mc().options.keyUse, true);
        Thread.sleep(1500);
        report.check("termal gündüz çizilir", shoot("gunduz-termal") == 0);
        key(mc().options.keyUse, false);
        command("kill @e[tag=deneme]");
        // Siper: önündeki bloğa dayanınca yazı çıkar, nefes tutunca çubuk azalır.
        command("setblock 1 150 0 minecraft:stone");
        put(0, GunItem.full(Gun.KX338));
        look(-90, 0);
        Thread.sleep(1200);
        key(mc().options.keyUse, true);
        key(mc().options.keySprint, true);
        Thread.sleep(2600);
        report.check("siperden destek ve nefes göstergesi çizilir", shoot("destek-nefes") == 0);
        key(mc().options.keySprint, false);
        key(mc().options.keyUse, false);
        command("setblock 1 150 0 minecraft:air");
        put(0, ItemStack.EMPTY);
        Thread.sleep(400);
    }

    private static ItemStack scoped(Attachment.Optic optic) {
        ItemStack stack = GunItem.full(Gun.KX338);
        GunItem.setState(stack, GunItem.state(stack).withOptic(optic).withCharge(60));
        return stack;
    }

    void click(String what) throws Exception {
        get(() -> {
            int[] at = ((BenchScreen) mc().gui.screen()).spot(what);
            return mc().gui.screen().mouseClicked(new MouseButtonEvent(at[0], at[1], new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        });
        Thread.sleep(400);
    }

    private void language(String code) throws Exception {
        get(() -> {
            mc().getLanguageManager().setSelected(code);
            mc().options.languageCode = code;
            return mc().reloadResourcePacks();
        }).get(120, TimeUnit.SECONDS);
        // Yükleme perdesi kalksın.
        waitFor("yükleme perdesi", 30, () -> mc().gui.overlay() == null);
        Thread.sleep(1500);
    }

    /** Tezgâh: bloklar, ekran her türde, survivalda malzemeyle üretim, İngilizce ekran. */
    private void bench() throws Exception {
        put(0, ItemStack.EMPTY);
        get(() -> {
            mc().player.connection.sendCommand("tp @s 0.5 150 3.5 90 8");
            return null;
        });
        Thread.sleep(1200);
        report.check("tezgâh blokları çizilir", shoot("tezgah-bloklar") == 0);
        get(() -> {
            mc().player.connection.sendCommand("gamemode survival");
            mc().player.connection.sendCommand("clear");
            for (String give : new String[] {"steel 26", "gun_barrel 2", "gun_action 1", "ammo_556 45", "ballistic_chestplate_1[damage=300]"}) {
                mc().player.connection.sendCommand("give @s barrelworks:" + give);
            }
            for (String give : new String[] {"diamond 5", "redstone 12", "copper_ingot 20", "gunpowder 9", "oak_planks 32", "white_wool 6"}) {
                mc().player.connection.sendCommand("give @s minecraft:" + give);
            }
            return null;
        });
        waitFor("malzeme", 10, () -> mc().player.getInventory().countItem(net.minecraft.world.item.Items.OAK_PLANKS) == 32);
        BlockPos second = new BlockPos(-3, 150, 3);
        get(() -> mc().gameMode.useItemOn(mc().player, InteractionHand.MAIN_HAND, new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(second).add(0.5, 0, 0), Direction.EAST, second, false)));
        waitFor("tezgâh ekranı", 5, () -> mc().gui.screen() instanceof BenchScreen);
        Thread.sleep(500);
        for (String group : new String[] {"gun", "ammo", "attachment", "armor", "gear", "part"}) {
            click(group);
            report.check("tezgâh ekranı çizilir: " + group, shoot("tezgah-" + group) == 0);
        }
        click("gun");
        click("gun_tk4");
        shoot("tezgah-tk4-eksik");
        click("uret");
        report.check("eksik malzemeyle üretmez", get(() -> mc().player.getInventory().countItem(ModItems.gun(Gun.TK4))) == 0);
        click("part");
        click("gun_action");
        click("uret");
        waitFor("mekanizma", 5, () -> mc().player.getInventory().countItem(ModItems.GUN_ACTION.get()) == 2);
        click("gun");
        click("gun_tk4");
        shoot("tezgah-tk4-hazir");
        click("uret");
        waitFor("silah", 5, () -> mc().player.getInventory().countItem(ModItems.gun(Gun.TK4)) == 1);
        report.check("düğmelerle parça ve silah üretilir", true);
        click("onarim");
        report.check("onarım ekranı çizilir", shoot("tezgah-onarim") == 0);
        click("uret");
        waitFor("onarım", 5, () -> mc().player.getInventory().getNonEquipmentItems().stream().noneMatch(ItemStack::isDamaged));
        report.check("yelek tezgâhta onarılır", true);
        click("gun");
        language("en_us");
        report.check("İngilizce tezgâh ekranı çizilir", shoot("tezgah-ingilizce") == 0);
        language("tr_tr");
        close();
        get(() -> {
            mc().player.connection.sendCommand("clear");
            mc().player.connection.sendCommand("gamemode creative");
            mc().player.connection.sendCommand("tp @s 0.5 150 0.5 -90 0");
            return null;
        });
        waitFor("yaratıcı mod", 5, () -> mc().player.isCreative());
        Thread.sleep(800);
    }

    void command(String command) throws Exception {
        get(() -> {
            mc().player.connection.sendCommand(command);
            return null;
        });
    }

    /** Set üç seviyede oyuncunun ve kuklanın üstünde; kanama ve bandaj. */
    private void armor() throws Exception {
        String[][] parts = {{"head", "helmet"}, {"chest", "chestplate"}, {"legs", "leggings"}, {"feet", "boots"}};
        put(0, ItemStack.EMPTY);
        command("tp @s 0.4 150 -3.1 50.7 6");
        for (int level = 1; level <= 3; level++) {
            for (String[] part : parts) {
                command("item replace entity nobetci armor." + part[0] + " with barrelworks:ballistic_" + part[1] + "_" + level);
                command("item replace entity @e[type=barrelworks:target_dummy,x=6.5,y=150,z=0.5,distance=..1] armor." + part[0] + " with barrelworks:ballistic_" + part[1] + "_" + level);
            }
            Thread.sleep(1200);
            report.check("set oyuncunun üstünde çizilir, seviye " + level, shoot("zirh-" + level) == 0);
        }
        command("tp @s 3.9 150 0.5 -90 4");
        Thread.sleep(1200);
        report.check("set kuklanın üstünde çizilir", shoot("zirh-kukla") == 0);
        for (String[] part : parts) {
            command("item replace entity nobetci armor." + part[0] + " with air");
            command("item replace entity @e[type=barrelworks:target_dummy,x=6.5,y=150,z=0.5,distance=..1] armor." + part[0] + " with air");
        }
        command("tp @s 0.5 150 0.5 -90 0");
        command("gamemode survival");
        waitFor("survival", 5, () -> !mc().player.isCreative());
        command("item replace entity @s hotbar.0 with barrelworks:bandage 3");
        command("effect give @s barrelworks:bleeding 20");
        waitFor("kanama", 5, () -> mc().player.hasEffect(com.cayadev.barrelworks.effect.ModEffects.BLEEDING));
        Thread.sleep(700);
        key(mc().options.keyUse, true);
        Thread.sleep(800);
        report.check("bandaj ve kanama göstergesi çizilir", shoot("bandaj") == 0);
        Thread.sleep(1500);
        key(mc().options.keyUse, false);
        report.check("bandaj oyunda kanamayı durdurur", !get(() -> mc().player.hasEffect(com.cayadev.barrelworks.effect.ModEffects.BLEEDING)));
        command("gamemode creative");
        waitFor("yaratıcı mod", 5, () -> mc().player.isCreative());
        put(0, ItemStack.EMPTY);
    }

    /** Kuklaya ateş: üstünde hasar yazısı, ekranda isabet işareti. */
    private void target() throws Exception {
        put(0, GunItem.full(Gun.NT9));
        Thread.sleep(900);
        for (int[] at : new int[][] {{-90, 0}, {-63, 1}}) {
            look(at[0], at[1]);
            key(mc().options.keyAttack, true);
            Thread.sleep(150);
            key(mc().options.keyAttack, false);
            Thread.sleep(150);
            shoot("kukla" + at[0]);
            Thread.sleep(700);
        }
        // İzler 80 saniyede silinir; öncekilere güvenmeden yere yenileri açılır.
        look(-90, 40);
        for (int i = 0; i < 8; i++) {
            key(mc().options.keyAttack, true);
            Thread.sleep(150);
            key(mc().options.keyAttack, false);
            Thread.sleep(200);
        }
        Thread.sleep(400);
        report.check("mermi izleri çizilir: " + get(BulletHoleDecals::count), get(BulletHoleDecals::count) > 5);
    }

    private void survival() throws Exception {
        put(1, new ItemStack(ModItems.ammo(Gun.TK4.ammo()), 47));
        put(0, GunItem.full(Gun.TK4));
        Thread.sleep(1000);
        get(() -> {
            mc().player.connection.sendCommand("gamemode survival");
            return null;
        });
        waitFor("survival", 5, () -> !mc().player.isCreative());
        Thread.sleep(6000);
        look(-70, 25);
        key(mc().options.keyAttack, true);
        Thread.sleep(700);
        key(mc().options.keyAttack, false);
        Thread.sleep(300);
        int left = rounds();
        shoot("survival-mermi");
        press("key.barrelworks.reload");
        Thread.sleep(3200);
        int reserve = get(() -> mc().player.getInventory().countItem(ModItems.ammo(Gun.TK4.ammo())));
        report.note("survival: " + left + " kaldı, doldurunca " + rounds() + ", yedek " + reserve);
        report.check("survivalda doldurma yalnız eksik mermiyi alır", left < 31 && rounds() == 31 && reserve == 47 - (31 - left));
        shoot("survival-dolu");
    }

    // --- Yardımcılar

    static Minecraft mc() {
        return Minecraft.getInstance();
    }

    static <T> T get(Supplier<T> work) throws Exception {
        return CompletableFuture.supplyAsync(work, mc()).get(60, TimeUnit.SECONDS);
    }

    static void waitFor(String what, int seconds, BooleanSupplier condition) throws Exception {
        for (int i = 0; i < seconds * 5; i++) {
            if (mc() != null && get(condition::getAsBoolean)) {
                return;
            }
            Thread.sleep(200);
        }
        throw new IllegalStateException("beklenen olmadı: " + what);
    }

    /** Resmi kaydeder. @return eksik dokunun mor noktalarının sayısı */
    int shoot(String name) throws Exception {
        picture = new CompletableFuture<>();
        get(() -> {
            Screenshot.grab(new File("resimler"), name + ".png", mc().gameRenderer.mainRenderTarget(), 1, message -> { });
            return null;
        });
        int missing = picture.get(30, TimeUnit.SECONDS);
        if (missing > 0) {
            report.note("eksik doku noktası " + name + ": " + missing);
        }
        return missing;
    }

    /** Gelişim ve tarif bildirimleri ekranların üstünü örtmesin. */
    @SubscribeEvent
    public void onToast(net.neoforged.neoforge.client.event.ToastAddEvent event) {
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPicture(ScreenshotEvent event) {
        NativeImage image = event.getImage();
        int missing = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getPixel(x, y);
                if ((argb >> 16 & 255) > 240 && (argb >> 8 & 255) < 10 && (argb & 255) > 240) {
                    missing++;
                }
            }
        }
        picture.complete(missing);
    }
}
