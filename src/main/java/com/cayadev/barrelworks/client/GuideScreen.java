package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.compat.client.ModScreen;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.item.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Saha rehberi: solda konular, sağda eşyalarıyla birlikte anlatım. Yazılar dil dosyasındadır. */
public final class GuideScreen extends ModScreen {
    private static final int W = 372;
    private static final int H = 214;
    private static final int LEFT = 104;
    private static final int LINE = 10;

    private record Topic(String key, Supplier<List<ItemLike>> items) {
    }

    private static final List<Topic> TOPICS = List.of(
            new Topic("start", () -> List.of(ModItems.gun(Gun.BT1), ModItems.gun(Gun.CT2), ModBlocks.GUN_BENCH.get())),
            new Topic("bench", () -> List.of(ModBlocks.GUN_BENCH.get(), ModItems.STEEL.get(), ModItems.GUN_BARREL.get(), ModItems.GUN_ACTION.get(), ModItems.CASING.get())),
            new Topic("guns", () -> List.of(ModItems.gun(Gun.RV44), ModItems.gun(Gun.LK30), ModItems.gun(Gun.TK4), ModItems.gun(Gun.YS12), ModItems.gun(Gun.FS45), ModItems.gun(Gun.KX338), ModItems.gun(Gun.BL40))),
            new Topic("ammo", () -> ModItems.allAmmo().stream().filter(item -> !net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath().contains("9mm_")).limit(9).map(item -> (ItemLike) item).toList()),
            new Topic("parts", () -> List.of(ModItems.attachment("red_dot"), ModItems.attachment("scope_4x"), ModItems.attachment("suppressor"), ModItems.attachment("extended"), ModItems.attachment("vertical_grip"), ModItems.attachment("night_scope"))),
            new Topic("care", () -> List.of(ModItems.REPAIR_KIT.get(), ModItems.STEEL.get(), ModItems.paint(Paint.DESERT), ModItems.paint(Paint.GOLD), ModItems.paint(Paint.NONE))),
            new Topic("armour", () -> ModItems.allArmor().stream().limit(8).map(item -> (ItemLike) item).toList()),
            new Topic("medical", () -> List.of(ModItems.BANDAGE.get(), ModItems.MEDKIT.get(), ModItems.ADRENALINE.get())),
            new Topic("worn", () -> List.of(ModItems.NIGHT_GOGGLES.get(), ModItems.GAS_MASK.get(), ModItems.AMMO_VEST.get(), ModItems.PARACHUTE.get(), ModItems.CAMO.get(0).get(), ModItems.CAMO.get(1).get(), ModItems.CAMO.get(2).get())),
            new Topic("tools", () -> List.of(ModItems.COMBAT_KNIFE.get(), ModItems.BINOCULARS.get(), ModItems.AMMO_BOX.get())),
            new Topic("grenades", () -> List.of(ModItems.bomb(Bomb.FRAG), ModItems.bomb(Bomb.FLASH), ModItems.bomb(Bomb.SMOKE), ModItems.bomb(Bomb.MOLOTOV))),
            new Topic("field", () -> List.of(ModBlocks.SANDBAG.get(), ModBlocks.BARBED_WIRE.get(), ModBlocks.LANDMINE.get(), ModBlocks.REMOTE_CHARGE.get(), ModItems.DETONATOR.get(), ModBlocks.TURRET.get(), ModBlocks.GUN_RACK.get(), ModBlocks.AMMO_CRATE.get())),
            new Topic("world", () -> List.of(ModBlocks.GUN_BENCH.get(), net.minecraft.world.item.Items.EMERALD, ModItems.TARGET_DUMMY.get(), ModBlocks.RANGE_BOARD.get())),
            new Topic("keys", List::of));

    /** Son açılan konu, kitap kapanınca da hatırlanır. */
    private static int open;
    private double scroll;

    public GuideScreen() {
        super(Component.translatable("item.barrelworks.field_guide"));
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return Math.max(2, (height - H) / 2);
    }

    private int row() {
        return (H - 32) / TOPICS.size();
    }

    /** Konu düğmesinin ortası; istemci denemesi buraya tıklar. */
    public int[] spot(String topic) {
        for (int i = 0; i < TOPICS.size(); i++) {
            if (TOPICS.get(i).key().equals(topic)) {
                return new int[] {left() + LEFT / 2, top() + 26 + i * row() + row() / 2};
            }
        }
        return null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && event.x() >= left() + 6 && event.x() < left() + LEFT) {
            int i = (int) Math.floor((event.y() - top() - 26) / row());
            if (i >= 0 && i < TOPICS.size()) {
                open = i;
                scroll = 0;
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double turn) {
        scroll -= turn * LINE * 2;
        return true;
    }

    private static List<KeyMapping> keys() {
        return List.of(BarrelworksClient.RELOAD, BarrelworksClient.REFIT, BarrelworksClient.FIRE_MODE, BarrelworksClient.ROUND, BarrelworksClient.INSPECT, BarrelworksClient.GOGGLES, BarrelworksClient.VEST);
    }

    /** Konunun satırları; boş satır paragrafı ayırır. */
    private List<String> lines(Topic topic, int room) {
        List<String> lines = new ArrayList<>();
        for (String part : GunUi.tr("barrelworks.guide." + topic.key() + ".text").split("\n")) {
            lines.addAll(GunSheet.wrap(font, part, room));
            lines.add("");
        }
        if (topic.key().equals("keys")) {
            for (KeyMapping key : keys()) {
                lines.addAll(GunSheet.wrap(font, "[" + key.getTranslatedKeyMessage().getString() + "] " + GunUi.tr(key.getName()), room));
            }
        }
        return lines;
    }

    @Override
    protected void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        GunUi.panel(g, x, y, W, H);
        g.text(font, title, x + 8, y + 7, GunUi.TEXT, true);
        g.fill(x + 6, y + 21, x + W - 6, y + 22, GunUi.LINE);
        g.fill(x + LEFT + 2, y + 26, x + LEFT + 3, y + H - 8, GunUi.LINE);
        int step = row();
        for (int i = 0; i < TOPICS.size(); i++) {
            int at = y + 26 + i * step;
            boolean hot = mouseX >= x + 6 && mouseX < x + LEFT && mouseY >= at && mouseY < at + step;
            if (i == open || hot) {
                GunUi.cut(g, x + 6, at, LEFT - 8, step, i == open ? 0xFF1C3A4A : GunUi.BOX_HOVER);
            }
            g.text(font, GunUi.fit(font, GunUi.tr("barrelworks.guide." + TOPICS.get(i).key()), LEFT - 16), x + 11, at + (step - 7) / 2, i == open ? GunUi.ACCENT : GunUi.TEXT, false);
        }

        Topic topic = TOPICS.get(open);
        int from = x + LEFT + 10;
        int room = W - LEFT - 18;
        g.text(font, GunUi.tr("barrelworks.guide." + topic.key()), from, y + 27, GunUi.ACCENT, false);
        List<ItemLike> items = topic.items().get();
        ItemStack hover = ItemStack.EMPTY;
        for (int i = 0; i < items.size(); i++) {
            int at = from + i * 21;
            boolean on = mouseX >= at && mouseX < at + 20 && mouseY >= y + 39 && mouseY < y + 59;
            GunUi.cut(g, at, y + 39, 20, 20, on ? GunUi.BOX_HOVER : 0xFF3A4654);
            ItemStack stack = new ItemStack(items.get(i));
            g.fakeItem(stack, at + 2, y + 41);
            if (on) {
                hover = stack;
            }
        }
        int start = y + (items.isEmpty() ? 41 : 65);
        int bottom = y + H - 8;
        List<String> lines = lines(topic, room);
        scroll = Math.clamp(scroll, 0, Math.max(0, lines.size() * LINE - (bottom - start)));
        g.enableScissor(from, start, from + room + 2, bottom);
        for (int i = 0; i < lines.size(); i++) {
            int at = start + i * LINE - (int) scroll;
            if (at > start - LINE && at < bottom) {
                g.text(font, lines.get(i), from, at, 0xFFD6DEE7, false);
            }
        }
        g.disableScissor();
        int all = lines.size() * LINE;
        if (all > bottom - start) {
            int bar = Math.max(12, (bottom - start) * (bottom - start) / all);
            int at = start + (int) (scroll / (all - (bottom - start)) * (bottom - start - bar));
            g.fill(x + W - 6, at, x + W - 4, at + bar, GunUi.FAINT);
        }
        if (!hover.isEmpty()) {
            g.setTooltipForNextFrame(font, List.of(hover.getHoverName()), java.util.Optional.empty(), ItemStack.EMPTY, mouseX, mouseY);
        }
    }
}
