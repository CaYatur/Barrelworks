package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.compat.client.ModScreen;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.Ammo;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bench.Cost;
import com.cayadev.barrelworks.core.Bench.Group;
import com.cayadev.barrelworks.core.Bench.Recipe;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.GunText;
import com.cayadev.barrelworks.item.BallisticArmorItem;
import com.cayadev.barrelworks.net.BenchPayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Tezgâh ekranı: solda türler, ortada tarifler ve seçilen eşya, sağda malzemeler ve Üret düğmesi. */
public final class BenchScreen extends ModScreen {
    private static final int W = 372;
    private static final int H = 214;
    private static final int LEFT = 62;
    private static final int RIGHT = 128;
    private static final int CELL = 20;
    /** Koyu silahlar koyu zeminde kaybolmasın. */
    private static final int CELL_BACK = 0xFF3A4654;

    /** Tür başına son seçilen tarif, ekran kapanınca da hatırlanır. */
    private static final Map<Group, String> CHOSEN = new EnumMap<>(Group.class);
    /** null: onarım sekmesi. */
    private static Group group = Group.GUN;
    private static final String STEEL = "barrelworks:steel";
    /** Onarılmak üzere seçilen eşyanın çantadaki yeri. */
    private int chosenSlot = -1;

    private final BlockPos pos;
    /** Malzeme örneklerinin (her türlü kalas gibi) sırayla dönen resmi için. */
    private int clock;

    public BenchScreen(BlockPos pos) {
        super(Component.translatable("block.barrelworks.gun_bench"));
        this.pos = pos;
    }

    private record Box(int x, int y, int w, int h) {
        boolean over(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        int[] middle() {
            return new int[] {x + w / 2, y + h / 2};
        }
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return Math.max(2, (height - H) / 2);
    }

    private int tier() {
        BlockState state = minecraft == null || minecraft.level == null ? null : minecraft.level.getBlockState(pos);
        return state != null && state.getBlock() instanceof GunBenchBlock ? state.getValue(GunBenchBlock.TIER) : 0;
    }

    private static List<Group> groups() {
        List<Group> groups = new ArrayList<>();
        for (Group each : Group.values()) {
            if (!Bench.of(each).isEmpty()) {
                groups.add(each);
            }
        }
        return groups;
    }

    private static Recipe chosen() {
        Recipe recipe = Bench.get(CHOSEN.getOrDefault(group, ""));
        return recipe == null ? listed().get(0) : recipe;
    }

    /** Sunucunun kapattığı silah listede görünmez; hepsi kapalıysa liste boş kalmasın diye hepsi görünür. */
    private static List<Recipe> listed() {
        List<Recipe> all = Bench.of(group);
        List<Recipe> open = all.stream().filter(Workbench::allowed).toList();
        return open.isEmpty() ? all : open;
    }

    /** Çantadaki ve giyilen, tezgâhta onarılabilen yıpranmış eşyaların yerleri. */
    private List<Integer> worn() {
        List<Integer> slots = new ArrayList<>();
        Inventory inventory = minecraft.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (Workbench.repairSteel(inventory.getItem(i)) > 0) {
                slots.add(i);
            }
        }
        return slots;
    }

    /** Onarılacak eşya; seçilen onarıldıysa sıradaki, hiç yoksa -1. */
    private int repairing() {
        List<Integer> worn = worn();
        return worn.isEmpty() ? -1 : worn.contains(chosenSlot) ? chosenSlot : worn.get(0);
    }

    // --- Yerleşim

    private Box tab(int i) {
        return new Box(left() + 6, top() + 26 + i * 22, LEFT - 8, 19);
    }

    private int columns() {
        return (W - LEFT - RIGHT - 14) / CELL;
    }

    private Box cell(int i) {
        return new Box(left() + LEFT + 6 + i % columns() * CELL, top() + 104 + i / columns() * CELL, CELL - 1, CELL - 1);
    }

    /** @param i 0 bir, 1 beş, 2 elden geldiğince */
    private Box make(int i) {
        int x = left() + W - RIGHT + 2;
        return i == 0 ? new Box(x, top() + H - 27, RIGHT - 62, 19) : new Box(x + RIGHT - 60 + (i - 1) * 27, top() + H - 27, 25, 19);
    }

    private Box upgrade() {
        return new Box(left() + W - RIGHT + 2, top() + 4, RIGHT - 8, 14);
    }

    /** Denemenin tıklayacağı yer: tür, "onarim", tarif, "uret" veya "yukselt". */
    public int[] spot(String what) {
        if (what.equals("onarim")) {
            return tab(groups().size()).middle();
        }
        if (what.equals("uret")) {
            return make(0).middle();
        }
        if (what.equals("yukselt")) {
            return upgrade().middle();
        }
        List<Group> groups = groups();
        for (int i = 0; i < groups.size(); i++) {
            if (groups.get(i).key().equals(what)) {
                return tab(i).middle();
            }
        }
        List<Recipe> recipes = listed();
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).id().equals(what)) {
                return cell(i).middle();
            }
        }
        return null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        clock++;
        if (tier() == 0 || minecraft.player == null || !minecraft.player.isAlive() || minecraft.player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 64) {
            onClose();
        }
    }

    private void send(String recipe, int times) {
        if (minecraft.player != null && minecraft.player.connection.hasChannel(BenchPayload.TYPE)) {
            ClientPacketDistributor.sendToServer(new BenchPayload(pos, recipe, times));
        }
    }

    private boolean free() {
        return minecraft.player.getAbilities().instabuild;
    }

    private int times(List<Cost> costs) {
        Inventory inventory = minecraft.player.getInventory();
        return free() ? Workbench.MOST : Bench.times(costs, item -> Workbench.count(inventory, item));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && minecraft.player != null) {
            List<Group> groups = groups();
            for (int i = 0; i < groups.size(); i++) {
                if (tab(i).over(event.x(), event.y())) {
                    group = groups.get(i);
                    return true;
                }
            }
            if (tab(groups.size()).over(event.x(), event.y())) {
                group = null;
                return true;
            }
            if (upgrade().over(event.x(), event.y())) {
                List<Cost> costs = Bench.upgrade(tier());
                if (!costs.isEmpty() && times(costs) > 0) {
                    send(BenchPayload.UPGRADE, 1);
                }
                return true;
            }
            if (group == null) {
                List<Integer> worn = worn();
                for (int i = 0; i < worn.size(); i++) {
                    if (cell(i).over(event.x(), event.y())) {
                        chosenSlot = worn.get(i);
                    }
                }
                if (make(0).over(event.x(), event.y()) && repairing() >= 0) {
                    send(BenchPayload.REPAIR, repairing());
                }
                return true;
            }
            List<Recipe> recipes = listed();
            for (int i = 0; i < recipes.size(); i++) {
                if (cell(i).over(event.x(), event.y())) {
                    CHOSEN.put(group, recipes.get(i).id());
                    return true;
                }
            }
            Recipe recipe = chosen();
            int most = recipe.tier() <= tier() ? times(recipe.costs()) : 0;
            for (int i = 0; i < 3; i++) {
                if (make(i).over(event.x(), event.y())) {
                    if (most > 0) {
                        send(recipe.id(), i == 0 ? 1 : Math.min(most, i == 1 ? 5 : Workbench.MOST));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    // --- Çizim

    @Override
    protected void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (minecraft.player == null) {
            return;
        }
        int x = left();
        int y = top();
        int tier = tier();
        GunUi.panel(g, x, y, W, H);
        g.text(font, title, x + 8, y + 7, GunUi.TEXT, true);
        g.text(font, GunUi.tr("barrelworks.bench.tier", tier), x + 14 + font.width(title), y + 7, GunUi.ACCENT, false);
        g.fill(x + 6, y + 21, x + W - 6, y + 22, GunUi.LINE);
        g.fill(x + LEFT, y + 26, x + LEFT + 1, y + H - 8, GunUi.LINE);
        g.fill(x + W - RIGHT - 5, y + 26, x + W - RIGHT - 4, y + H - 8, GunUi.LINE);

        List<Group> groups = groups();
        for (int i = 0; i < groups.size(); i++) {
            button(g, tab(i), GunUi.tr("barrelworks.bench.group." + groups.get(i).key()), groups.get(i) == group, true, mouseX, mouseY);
        }
        button(g, tab(groups.size()), GunUi.tr("barrelworks.bench.group.repair"), group == null, true, mouseX, mouseY);
        List<Component> hover;
        if (group == null) {
            hover = repairs(g, mouseX, mouseY);
        } else {
            Recipe recipe = chosen();
            hover = recipes(g, recipe, tier, mouseX, mouseY);
            details(g, Workbench.result(recipe), about(Workbench.result(recipe)));
            costs(g, recipe, tier, mouseX, mouseY);
        }
        List<Component> above = upgradeButton(g, tier, mouseX, mouseY);
        if (above != null || hover != null) {
            List<Component> lines = above != null ? above : hover;
            g.setTooltipForNextFrame(font, lines, java.util.Optional.empty(), ItemStack.EMPTY, mouseX, mouseY);
        }
    }

    private void button(GuiGraphicsExtractor g, Box box, String label, boolean on, boolean live, int mouseX, int mouseY) {
        boolean hot = live && box.over(mouseX, mouseY);
        GunUi.cut(g, box.x(), box.y(), box.w(), box.h(), on ? GunUi.ACCENT : hot ? GunUi.ACCENT : GunUi.LINE);
        GunUi.cut(g, box.x() + 1, box.y() + 1, box.w() - 2, box.h() - 2, on ? 0xFF1C3A4A : hot ? GunUi.BOX_HOVER : live ? GunUi.BOX : 0xFF12171D);
        String text = GunUi.fit(font, label, box.w() - 4);
        g.text(font, text, box.x() + (box.w() - font.width(text)) / 2, box.y() + (box.h() - 7) / 2, on || live ? GunUi.TEXT : GunUi.FAINT, false);
    }

    /** Türün bütün eşyaları; kademesi yetmeyen soluk ve kilit rengindedir. */
    private List<Component> recipes(GuiGraphicsExtractor g, Recipe chosen, int tier, int mouseX, int mouseY) {
        List<Component> hover = null;
        List<Recipe> recipes = listed();
        for (int i = 0; i < recipes.size(); i++) {
            Recipe recipe = recipes.get(i);
            Box box = cell(i);
            boolean open = recipe.tier() <= tier;
            boolean on = recipe == chosen;
            boolean ready = open && times(recipe.costs()) > 0;
            GunUi.cut(g, box.x(), box.y(), box.w(), box.h(), on ? GunUi.ACCENT : ready ? GunUi.GOOD : GunUi.LINE);
            GunUi.cut(g, box.x() + 1, box.y() + 1, box.w() - 2, box.h() - 2, on ? 0xFF1C3A4A : box.over(mouseX, mouseY) ? GunUi.BOX_HOVER : CELL_BACK);
            g.fakeItem(Workbench.result(recipe), box.x() + 1, box.y() + 1);
            if (!open) {
                g.fill(box.x() + 1, box.y() + 1, box.x() + box.w() - 1, box.y() + box.h() - 1, 0xB010151C);
                g.text(font, String.valueOf(recipe.tier()), box.x() + box.w() - 7, box.y() + box.h() - 9, GunUi.WARN, true);
            }
            if (box.over(mouseX, mouseY)) {
                hover = new ArrayList<>();
                hover.add(Workbench.result(recipe).getHoverName());
                if (!open) {
                    hover.add(Component.translatable("barrelworks.bench.needs_tier", recipe.tier()));
                }
            }
        }
        return hover;
    }

    private List<Component> repairs(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        List<Component> hover = null;
        Inventory inventory = minecraft.player.getInventory();
        List<Integer> worn = worn();
        int chosen = repairing();
        for (int i = 0; i < worn.size(); i++) {
            Box box = cell(i);
            boolean on = worn.get(i) == chosen;
            GunUi.cut(g, box.x(), box.y(), box.w(), box.h(), on ? GunUi.ACCENT : GunUi.LINE);
            GunUi.cut(g, box.x() + 1, box.y() + 1, box.w() - 2, box.h() - 2, on ? 0xFF1C3A4A : box.over(mouseX, mouseY) ? GunUi.BOX_HOVER : CELL_BACK);
            ItemStack stack = inventory.getItem(worn.get(i));
            g.fakeItem(stack, box.x() + 1, box.y() + 1);
            if (box.over(mouseX, mouseY)) {
                hover = List.of(stack.getHoverName());
            }
        }
        int x = left() + W - RIGHT + 2;
        if (chosen < 0) {
            int y = top() + 32;
            for (String part : GunSheet.wrap(font, GunUi.tr("barrelworks.bench.nothing_worn"), W - LEFT - RIGHT - 16)) {
                g.text(font, part, left() + LEFT + 8, y, GunUi.DIM, false);
                y += 10;
            }
            return hover;
        }
        ItemStack stack = inventory.getItem(chosen);
        int steel = Workbench.repairSteel(stack);
        details(g, stack, List.of(GunUi.tr("barrelworks.bench.condition", Workbench.condition(stack)), GunUi.tr("barrelworks.bench.repair_rule")));
        g.text(font, GunUi.tr("barrelworks.bench.costs"), x, top() + 28, GunUi.ACCENT, false);
        list(g, List.of(new Cost(STEEL, steel)), x, top() + 39, left() + W - 8, 18);
        boolean any = free() || Workbench.count(inventory, STEEL) > 0;
        if (!any) {
            g.text(font, GunUi.tr("barrelworks.bench.missing"), x, top() + H - 38, GunUi.BAD, false);
        }
        button(g, make(0), GunUi.tr("barrelworks.bench.repair"), false, any, mouseX, mouseY);
        return hover;
    }

    /** Seçilen eşya: büyük resmi, adı ve işe yarar iki satır. */
    private void details(GuiGraphicsExtractor g, ItemStack stack, List<String> about) {
        int x = left() + LEFT + 6;
        int w = W - LEFT - RIGHT - 16;
        int y = top() + 27;
        GunUi.cut(g, x, y, w, 72, GunUi.BOX);
        GunUi.cut(g, x + 3, y + 11, 50, 50, CELL_BACK);
        g.pose().pushMatrix();
        g.pose().translate(x + 4, y + 12);
        g.pose().scale(3F, 3F);
        g.fakeItem(stack, 0, 0);
        g.pose().popMatrix();
        int tx = x + 58;
        int room = x + w - tx - 3;
        String name = stack.getHoverName().getString() + (stack.getCount() > 1 ? " x" + stack.getCount() : "");
        int line = y + 5;
        for (String part : GunSheet.wrap(font, name, room)) {
            g.text(font, part, tx, line, GunUi.TEXT, true);
            line += 10;
        }
        line += 2;
        for (String text : about) {
            for (String part : GunSheet.wrap(font, text, room)) {
                if (line + 8 > y + 71) {
                    return;
                }
                g.text(font, part, tx, line, GunUi.DIM, false);
                line += 9;
            }
        }
    }

    private static List<String> about(ItemStack stack) {
        Gun gun = GunItem.of(stack);
        if (gun != null) {
            List<String> lines = new ArrayList<>();
            lines.add(GunUi.tr("barrelworks.bench.clip", gun.clip()));
            lines.add(gun.isLauncher() ? GunUi.tr(gun.ammo() == Ammo.GRENADE ? "barrelworks.sheet.grenade" : "barrelworks.sheet.rocket", GunText.number(DamageTable.blast(gun.ammo())))
                    : GunUi.tr("barrelworks.bench.kills", GunText.kills(gun, HitZone.BODY, DamageTable.Set.NONE), GunText.kills(gun, HitZone.HEAD, DamageTable.Set.NONE)));
            return lines;
        }
        if (stack.getItem() instanceof BallisticArmorItem armor) {
            List<String> lines = new ArrayList<>();
            lines.add(GunUi.tr("tooltip.barrelworks.ballistic", Math.round(armor.set().protection() * 100)));
            lines.add(armor.set().level() == 1 ? GunUi.tr("barrelworks.bench.armor_free") : GunUi.tr("barrelworks.bench.armor_slow", Math.round(armor.set().slowdown() * 100)));
            return lines;
        }
        String key = "tooltip.barrelworks." + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return Language.getInstance().has(key) ? List.of(GunUi.tr(key)) : List.of();
    }

    /** Malzemenin adı; etiketlerin kendi adı vardır (her türlü kalas gibi). */
    private static String name(Cost cost) {
        return cost.item().startsWith("#") ? GunUi.tr("barrelworks.bench.tag." + cost.item().substring(cost.item().indexOf(':') + 1)) : icon(cost, 0).getHoverName().getString();
    }

    private static ItemStack icon(Cost cost, int clock) {
        if (!cost.item().startsWith("#")) {
            return new ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(cost.item())));
        }
        var matches = Workbench.matches(cost.item());
        List<ItemStack> all = BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(matches).toList();
        return all.isEmpty() ? ItemStack.EMPTY : all.get(clock / 20 % all.size());
    }

    private void costs(GuiGraphicsExtractor g, Recipe recipe, int tier, int mouseX, int mouseY) {
        int x = left() + W - RIGHT + 2;
        int right = left() + W - 8;
        int y = top() + 28;
        g.text(font, GunUi.tr("barrelworks.bench.costs"), x, y, GunUi.ACCENT, false);
        GunUi.right(g, font, GunUi.tr("barrelworks.bench.have_need"), right, y, GunUi.FAINT, false);
        y += 11;
        list(g, recipe.costs(), x, y, right, 18);
        boolean open = recipe.tier() <= tier;
        int most = open ? times(recipe.costs()) : 0;
        if (!open) {
            g.text(font, GunUi.tr("barrelworks.bench.needs_tier", recipe.tier()), x, top() + H - 38, GunUi.WARN, false);
        } else if (most == 0) {
            g.text(font, GunUi.tr("barrelworks.bench.missing"), x, top() + H - 38, GunUi.BAD, false);
        }
        String[] labels = {GunUi.tr("barrelworks.bench.make"), "x5", GunUi.tr("barrelworks.bench.all")};
        for (int i = 0; i < 3; i++) {
            button(g, make(i), labels[i], false, most > 0, mouseX, mouseY);
        }
    }

    private void list(GuiGraphicsExtractor g, List<Cost> costs, int x, int y, int right, int row) {
        Inventory inventory = minecraft.player.getInventory();
        for (Cost cost : costs) {
            int have = Workbench.count(inventory, cost.item());
            boolean enough = free() || have >= cost.count();
            g.fakeItem(icon(cost, clock), x, y);
            String amount = have + "/" + cost.count();
            int color = enough ? GunUi.TEXT : GunUi.BAD;
            GunUi.right(g, font, amount, right, y + 4, color, false);
            g.text(font, GunUi.fit(font, name(cost), right - x - 24 - font.width(amount)), x + 19, y + 4, color, false);
            y += row;
        }
    }

    /** Yükseltme düğmesi; üstüne gelince bedeli görünür. */
    private List<Component> upgradeButton(GuiGraphicsExtractor g, int tier, int mouseX, int mouseY) {
        List<Cost> costs = Bench.upgrade(tier);
        if (costs.isEmpty()) {
            GunUi.right(g, font, GunUi.tr("barrelworks.bench.top"), left() + W - 8, top() + 7, GunUi.DIM, false);
            return null;
        }
        boolean ready = times(costs) > 0;
        button(g, upgrade(), GunUi.tr("barrelworks.bench.upgrade", tier + 1), ready, true, mouseX, mouseY);
        if (!upgrade().over(mouseX, mouseY)) {
            return null;
        }
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("barrelworks.bench.upgrade_costs"));
        for (Cost cost : costs) {
            lines.add(Component.translatable("barrelworks.bench.cost_line", name(cost), Workbench.count(minecraft.player.getInventory(), cost.item()), cost.count()));
        }
        return lines;
    }
}
