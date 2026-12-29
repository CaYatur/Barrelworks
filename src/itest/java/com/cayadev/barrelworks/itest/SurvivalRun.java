package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.Guns;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Boş elle başlayan oyuncu üçüncü kademeye kadar gider. Maden, ağaç ve canavar yanına konur; geri kalan her şey oyunun
 * kendi yolundan yapılır: doğru aletle kırılır, çalışma masasında ve fırında üretilir, canavar vurularak öldürülür.
 */
final class SurvivalRun {
    private static final int Y = GunRange.Y;
    private static final BlockPos MINE = new BlockPos(2, Y, 0);
    private static final BlockPos TABLE = new BlockPos(0, Y, 2);
    private static final BlockPos FURNACE = new BlockPos(1, Y, 2);
    private static final BlockPos BLAST = new BlockPos(-1, Y, 2);
    private static final BlockPos BENCH = new BlockPos(-2, Y, 1);

    /** Kırılınca bu eşyayı veren blok ve gereken alet. */
    private record Ore(Block block, String tool) {
    }

    private record Craft(int out, Map<String, Integer> in) {
    }

    private record Smelt(String in, boolean blast) {
    }

    private static final Map<String, Ore> ORES = new HashMap<>();
    private static final Map<String, Craft> CRAFTS = new HashMap<>();
    private static final Map<String, Smelt> SMELTS = new HashMap<>();
    private static final Map<String, EntityType<? extends Mob>> MOBS = new HashMap<>();
    private static final Map<String, String> TAGS = Map.of("#minecraft:planks", "oak_planks", "#minecraft:wool", "white_wool");

    static {
        ore("oak_log", Blocks.OAK_LOG, "");
        ore("sand", Blocks.SAND, "");
        ore("flint", Blocks.GRAVEL, "");
        ore("cobblestone", Blocks.STONE, "wooden_pickaxe");
        ore("coal", Blocks.COAL_ORE, "wooden_pickaxe");
        ore("raw_copper", Blocks.COPPER_ORE, "stone_pickaxe");
        ore("raw_iron", Blocks.IRON_ORE, "stone_pickaxe");
        ore("redstone", Blocks.REDSTONE_ORE, "iron_pickaxe");
        ore("diamond", Blocks.DIAMOND_ORE, "iron_pickaxe");
        ore("quartz", Blocks.NETHER_QUARTZ_ORE, "wooden_pickaxe");
        ore("amethyst_shard", Blocks.AMETHYST_CLUSTER, "iron_pickaxe");
        ore("ancient_debris", Blocks.ANCIENT_DEBRIS, "diamond_pickaxe");
        craft("oak_planks", 4, "oak_log", 1);
        craft("stick", 4, "oak_planks", 2);
        craft("crafting_table", 1, "oak_planks", 4);
        craft("wooden_pickaxe", 1, "oak_planks", 3, "stick", 2);
        craft("stone_pickaxe", 1, "cobblestone", 3, "stick", 2);
        craft("stone_sword", 1, "cobblestone", 2, "stick", 1);
        craft("furnace", 1, "cobblestone", 8);
        craft("iron_pickaxe", 1, "iron_ingot", 3, "stick", 2);
        craft("diamond_pickaxe", 1, "diamond", 3, "stick", 2);
        craft("blast_furnace", 1, "iron_ingot", 5, "furnace", 1, "smooth_stone", 3);
        craft("iron_nugget", 9, "iron_ingot", 1);
        craft("observer", 1, "cobblestone", 6, "redstone", 2, "quartz", 1);
        craft("barrelworks:gun_bt1", 1, "copper_ingot", 3, "flint", 1, "oak_planks", 2);
        craft("barrelworks:gun_bench", 1, "iron_ingot", 3, "redstone", 2, "crafting_table", 1, "oak_planks", 3);
        SMELTS.put("stone", new Smelt("cobblestone", false));
        SMELTS.put("smooth_stone", new Smelt("stone", false));
        SMELTS.put("glass", new Smelt("sand", false));
        SMELTS.put("iron_ingot", new Smelt("raw_iron", false));
        SMELTS.put("copper_ingot", new Smelt("raw_copper", false));
        SMELTS.put("netherite_scrap", new Smelt("ancient_debris", false));
        SMELTS.put("barrelworks:steel", new Smelt("iron_ingot", true));
        MOBS.put("gunpowder", EntityTypes.CREEPER);
        MOBS.put("white_wool", EntityTypes.SHEEP);
        MOBS.put("blaze_rod", EntityTypes.BLAZE);
    }

    private final Driver d;
    private final Bot a;
    /** Gerçek oyuncunun yalnız kazmaya harcayacağı süre, tick. */
    private double digging;
    private final Map<String, Integer> mined = new LinkedHashMap<>();
    private int smelted;
    private int kills;

    SurvivalRun(Driver d, Bot a) {
        this.d = d;
        this.a = a;
    }

    private static void ore(String item, Block block, String tool) {
        ORES.put(item, new Ore(block, tool));
    }

    private static void craft(String id, int out, Object... in) {
        Map<String, Integer> needs = new LinkedHashMap<>();
        for (int i = 0; i < in.length; i += 2) {
            needs.put((String) in[i], (Integer) in[i + 1]);
        }
        CRAFTS.put(id, new Craft(out, needs));
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
    }

    private int count(String id) {
        return a.player.getInventory().countItem(item(id));
    }

    void run() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("difficulty normal");
        d.console("time set noon");
        d.run(() -> {
            GunRange.platform(level());
            a.join();
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.getInventory().clearContent();
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), 0, 0, true);
        });
        d.ticks(30);
        d.console("tick sprint 60d");
        d.check("çantası boş başlar", () -> a.player.getInventory().isEmpty());

        obtain("crafting_table", 1);
        place("crafting_table", TABLE);
        obtain("wooden_pickaxe", 1);
        obtain("stone_pickaxe", 1);
        obtain("stone_sword", 1);
        obtain("furnace", 1);
        place("furnace", FURNACE);
        obtain("barrelworks:gun_bt1", 1);
        d.check("ilk silah bakırdan, tezgâhsız yapılır", () -> count("barrelworks:gun_bt1") == 1);
        obtain("gunpowder", 2);
        obtain("copper_ingot", 2);
        d.check("ilk mermi elde yapılır", () -> {
            make("barrelworks:ammo_9mm_by_hand");
            return count("barrelworks:ammo_9mm") == 8;
        });
        milestone("ilk silah ve sekiz mermi");
        shootDown("barrelworks:gun_bt1", EntityTypes.ZOMBIE);

        obtain("iron_pickaxe", 1);
        obtain("barrelworks:gun_bench", 1);
        place("barrelworks:gun_bench", BENCH);
        obtain("blast_furnace", 1);
        place("blast_furnace", BLAST);
        bench("gun_nt9");
        bench("ammo_9mm");
        d.check("birinci kademede tezgâhta NT-9 yapılır", () -> count("barrelworks:gun_nt9") == 1);
        milestone("birinci kademe, NT-9");
        shootDown("barrelworks:gun_nt9", EntityTypes.ZOMBIE);

        raise(1);
        bench("gun_tk4");
        for (int i = 0; i < 4; i++) {
            bench("ammo_556");
        }
        bench("ballistic_chestplate_1");
        d.run(() -> a.player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, take("barrelworks:ballistic_chestplate_1")));
        d.check("ikinci kademede TK-4 ve balistik yelek yapılır", () -> count("barrelworks:gun_tk4") == 1
                && a.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(item("barrelworks:ballistic_chestplate_1")));
        milestone("ikinci kademe, TK-4 ve yelek");

        obtain("diamond_pickaxe", 1);
        // Blaze gerçek mermiyle vurulur; çubuğu ganimet tablosundan düşer.
        while (d.get(() -> count("blaze_rod")) < 4) {
            shootDown("barrelworks:gun_tk4", EntityTypes.BLAZE);
            if (d.get(() -> count("barrelworks:ammo_556")) < 10) {
                bench("ammo_556");
            }
        }
        raise(2);
        bench("attach_scope_4x");
        bench("gun_kx338");
        bench("ammo_338");
        bench("ammo_338");
        d.check("üçüncü kademede KX-338 yapılır", () -> count("barrelworks:gun_kx338") == 1);
        milestone("üçüncü kademe, KX-338");
        shootDown("barrelworks:gun_kx338", EntityTypes.HUSK);

        d.check("tezgâh üçüncü kademede", () -> level().getBlockState(BENCH).getValue(GunBenchBlock.TIER) == 3);
        d.note("ölçüm survival kazılan: " + mined + ", fırından " + smelted + " eşya, öldürülen " + kills + " canavar");
        d.console("tick sprint stop");
        d.run(a::leave);
    }

    private void milestone(String what) {
        d.note("ölçüm survival: " + what + ", yalnız kazma süresi " + Math.round(digging / 20) + " sn");
    }

    // --- Eşya bulma

    private void obtain(String id, int n) throws Exception {
        int stuck = 0;
        while (d.get(() -> count(id)) < n) {
            int before = d.get(() -> count(id));
            if (ORES.containsKey(id)) {
                mine(id);
            } else if (SMELTS.containsKey(id)) {
                smelt(id, n - before);
            } else if (MOBS.containsKey(id)) {
                slay(id);
            } else if (CRAFTS.containsKey(id)) {
                Craft craft = CRAFTS.get(id);
                int times = (n - before + craft.out() - 1) / craft.out();
                // Alt malzemeler birbirini harcayabilir: hepsi birden elde olana kadar.
                gather(craft.in(), times);
                for (int i = 0; i < times; i++) {
                    d.run(() -> make(id.contains(":") ? id : "minecraft:" + id));
                }
            } else if (Bench.get(id.replace("barrelworks:", "")) != null) {
                bench(id.replace("barrelworks:", ""));
            } else {
                throw new IllegalStateException("nasıl bulunacağı bilinmiyor: " + id);
            }
            stuck = d.get(() -> count(id)) > before ? 0 : stuck + 1;
            if (stuck > 60) {
                throw new IllegalStateException("bulunamadı: " + id + " çanta " + d.get(() -> a.player.getInventory().getNonEquipmentItems().stream().filter(stack -> !stack.isEmpty()).toList().toString()));
            }
        }
    }

    private void gather(Map<String, Integer> needs, int times) throws Exception {
        for (int round = 0; round < 12; round++) {
            boolean all = true;
            for (var need : needs.entrySet()) {
                int n = need.getValue() * times;
                if (d.get(() -> count(need.getKey())) < n) {
                    all = false;
                    obtain(need.getKey(), n);
                }
            }
            if (all) {
                return;
            }
        }
        throw new IllegalStateException("toplanamadı: " + needs);
    }

    private ItemStack take(String id) {
        for (ItemStack stack : a.player.getInventory().getNonEquipmentItems()) {
            if (stack.is(item(id))) {
                return stack.split(1);
            }
        }
        throw new IllegalStateException(id);
    }

    /** Eşyayı çantadan ele alır, eldekini onun yerine koyar. */
    private void hold(String id) {
        var inventory = a.player.getInventory();
        for (int i = 0; i < inventory.getNonEquipmentItems().size(); i++) {
            if (inventory.getItem(i).is(item(id))) {
                ItemStack found = inventory.getItem(i);
                inventory.setItem(i, a.player.getMainHandItem());
                a.player.setItemInHand(InteractionHand.MAIN_HAND, found);
                return;
            }
        }
        throw new IllegalStateException("çantada yok: " + id);
    }

    private void collect() {
        for (ItemEntity drop : level().getEntitiesOfClass(ItemEntity.class, new AABB(a.player.blockPosition()).inflate(24))) {
            drop.setNoPickUpDelay();
            drop.playerTouch(a.player);
        }
    }

    private void mine(String id) throws Exception {
        Ore ore = ORES.get(id);
        if (!ore.tool().isEmpty() && d.get(() -> count("diamond_pickaxe") + count("iron_pickaxe")) == 0) {
            obtain(ore.tool(), 1);
        }
        d.run(() -> {
            BlockState state = ore.block().defaultBlockState();
            level().setBlockAndUpdate(MINE.below(), Blocks.STONE.defaultBlockState());
            level().setBlockAndUpdate(MINE, state);
            if (!ore.tool().isEmpty()) {
                hold(count("diamond_pickaxe") > 0 ? "diamond_pickaxe" : count("iron_pickaxe") > 0 ? "iron_pickaxe" : ore.tool());
            }
            if (state.requiresCorrectToolForDrops() && !a.player.hasCorrectToolForDrops(state)) {
                throw new IllegalStateException("alet yetmiyor: " + id);
            }
            digging += Math.ceil(1 / state.getDestroyProgress(a.player, level(), MINE)) + 5;
            if (!a.breaks(MINE)) {
                throw new IllegalStateException("kırılmadı: " + id);
            }
            mined.merge(id, 1, Integer::sum);
            collect();
        });
    }

    private void slay(String id) throws Exception {
        d.run(() -> hold("stone_sword"));
        Mob mob = d.get(() -> spawn(MOBS.get(id), 2));
        for (int i = 0; i < 60 && d.get(mob::isAlive); i++) {
            d.run(() -> {
                a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, mob.getEyePosition());
                a.player.attack(mob);
            });
            d.ticks(14);
        }
        d.ticks(22);
        kills++;
        d.run(this::collect);
    }

    private Mob spawn(EntityType<? extends Mob> type, double x) {
        Mob mob = type.create(level(), EntitySpawnReason.COMMAND);
        mob.setPos(x + 0.5, Y, 0.5);
        mob.setNoAi(true);
        level().addFreshEntity(mob);
        return mob;
    }

    /** Silahı doldurup canavarı vurarak öldürür; mermi çantadan gider. */
    private void shootDown(String gun, EntityType<? extends Mob> type) throws Exception {
        d.run(() -> hold(gun));
        d.ticks(10);
        Gun kind = d.get(() -> GunItem.of(a.player.getMainHandItem()));
        Mob mob = d.get(() -> spawn(type, 8));
        int shots = 0;
        while (d.get(mob::isAlive) && shots < 60) {
            if (d.get(() -> GunItem.state(a.player.getMainHandItem()).totalRounds()) == 0) {
                d.run(() -> Guns.get().reload(a.player));
                d.ticks(kind.shellByShell() ? 60 : kind.emptyReloadTicks() + 10);
                if (d.get(() -> GunItem.state(a.player.getMainHandItem()).totalRounds()) == 0) {
                    throw new IllegalStateException("mermi bitti: " + gun);
                }
            }
            d.run(() -> {
                a.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, mob.getEyePosition());
                Guns.get().shoot(a.player);
            });
            shots++;
            d.ticks((int) Math.ceil(kind.ticksPerShot()) + 2);
        }
        d.ticks(22);
        kills++;
        int used = shots;
        d.check(gun + " ile " + BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath() + " " + used + " atışta öldü", !d.get(mob::isAlive));
        d.run(this::collect);
    }

    // --- Üretme

    /** Oyunun kendi masasında, tarif kitabından yerleştirip sonucu alarak. */
    private void make(String id) {
        var recipe = d.server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, Identifier.parse(id))).orElseThrow(() -> new IllegalStateException("tarif yok: " + id));
        boolean table = level().getBlockState(TABLE).is(Blocks.CRAFTING_TABLE);
        if (table) {
            a.use(TABLE, Direction.UP);
        }
        AbstractCraftingMenu menu = (AbstractCraftingMenu) (table ? a.player.containerMenu : a.player.inventoryMenu);
        menu.handlePlacement(false, false, recipe, level(), a.player.getInventory());
        if (!menu.getResultSlot().hasItem()) {
            throw new IllegalStateException("masada çıkmadı: " + id);
        }
        menu.quickMoveStack(a.player, menu.getResultSlot().index);
        a.player.closeContainer();
    }

    private void smelt(String id, int n) throws Exception {
        Smelt smelt = SMELTS.get(id);
        int batch = Math.min(32, n);
        obtain(smelt.in(), batch);
        int fuel = (batch + 7) / 8;
        obtain("coal", fuel);
        BlockPos at = smelt.blast() ? BLAST : FURNACE;
        d.run(() -> {
            AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) level().getBlockEntity(at);
            furnace.setItem(0, pay(smelt.in(), batch));
            furnace.setItem(1, pay("coal", fuel));
        });
        d.waitFor("fırın: " + id, batch * 220 + 100, () -> ((AbstractFurnaceBlockEntity) level().getBlockEntity(at)).getItem(2).getCount() >= batch);
        d.run(() -> {
            AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) level().getBlockEntity(at);
            a.player.getInventory().add(furnace.getItem(2).copy());
            furnace.setItem(2, ItemStack.EMPTY);
            if (!furnace.getItem(1).isEmpty()) {
                a.player.getInventory().add(furnace.getItem(1).copy());
                furnace.setItem(1, ItemStack.EMPTY);
            }
        });
        smelted += batch;
    }

    private ItemStack pay(String id, int n) {
        for (int left = n; left > 0; left--) {
            take(id);
        }
        return new ItemStack(item(id), n);
    }

    private void place(String id, BlockPos at) {
        d.run(() -> {
            hold(id);
            a.use(at.below(), Direction.UP);
        });
        d.check("yere konur: " + id, () -> !level().getBlockState(at).isAir());
    }

    private void bench(String id) throws Exception {
        Bench.Recipe recipe = Bench.get(id);
        gather(needs(recipe.costs()), 1);
        int made = d.get(() -> Workbench.craft(a.player, BENCH, id, 1));
        if (made != 1) {
            throw new IllegalStateException("tezgâhta çıkmadı: " + id);
        }
    }

    private static Map<String, Integer> needs(List<Bench.Cost> costs) {
        Map<String, Integer> needs = new LinkedHashMap<>();
        costs.forEach(cost -> needs.put(TAGS.getOrDefault(cost.item(), cost.item().replace("minecraft:", "")), cost.count()));
        return needs;
    }

    private void raise(int from) throws Exception {
        gather(needs(Bench.upgrade(from)), 1);
        d.check("tezgâh " + (from + 1) + ". kademeye yükselir", () -> Workbench.upgrade(a.player, BENCH) && level().getBlockState(BENCH).getValue(GunBenchBlock.TIER) == from + 1);
    }
}
