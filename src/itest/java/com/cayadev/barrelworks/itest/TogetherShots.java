package com.cayadev.barrelworks.itest;

import static com.cayadev.barrelworks.itest.ClientItest.get;
import static com.cayadev.barrelworks.itest.ClientItest.mc;

import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import net.minecraft.world.item.ItemStack;

/** İki mod aynı istemcide: ortak tuşlar yalnız eldeki silahın modunda çalışır. */
final class TogetherShots {
    private final ClientItest c;

    TogetherShots(ClientItest c) {
        this.c = c;
    }

    /** Açık ekranın hangi modun olduğu, ekran yoksa boş. */
    private static String screen() throws Exception {
        return get(() -> mc().gui.screen() == null ? "" : mc().gui.screen().getClass().getName());
    }

    void run() throws Exception {
        ItemStack ours = GunItem.full(Gun.TK4);
        ItemStack theirs = get(() -> TogetherRun.other("gun_rifle"));
        for (boolean own : new boolean[] {true, false}) {
            c.put(0, own ? ours : theirs);
            get(() -> {
                mc().player.getInventory().setSelectedSlot(0);
                return null;
            });
            c.look(-90, 4);
            Thread.sleep(1500);
            String name = own ? "barrelworks" : "kulesavasi";
            c.report.check("resim tam: ikisi-" + name, c.shoot("ikisi-" + name) == 0);
            // Z ortak tuştur: iki modda da eklenti ekranı.
            c.press("key.barrelworks.refit");
            Thread.sleep(900);
            String open = screen();
            c.report.check("Z tuşu " + name + " silahında kendi ekranını açar: " + open, open.startsWith("com.cayadev." + name + "."));
            c.shoot("ikisi-ekran-" + name);
            c.close();
            c.key(mc().options.keyAttack, true);
            Thread.sleep(250);
            c.key(mc().options.keyAttack, false);
            c.press("key.barrelworks.reload");
            Thread.sleep(600);
            c.report.check("ateş ve doldurma hata vermez: " + name, get(() -> mc().player != null && mc().player.isAlive()));
            Thread.sleep(3500);
        }
        c.put(0, ItemStack.EMPTY);
    }
}
