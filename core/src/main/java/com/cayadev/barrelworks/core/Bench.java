package com.cayadev.barrelworks.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Silah tezgâhının kademeleri ve bütün tarifleri. Sunucu buradan üretir, ekran aynı listeyi gösterir. */
public final class Bench {
    public static final int TIERS = 3;

    public enum Group {
        GUN, AMMO, ATTACHMENT, ARMOR, GEAR, FIELD, PART;

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * Bir malzeme.
     *
     * @param item eşyanın kimliği; başında # varsa etiket (her türlü kalas gibi)
     */
    public record Cost(String item, int count) {
    }

    /**
     * @param item çıkan eşyanın kimliği, bu modun ad alanında değilse tam yazılır
     * @param base yükseltilen eşya: büyüsü, adı ve yıpranması çıkana geçer; yükseltme değilse null
     */
    public record Recipe(String id, Group group, int tier, String item, int count, List<Cost> costs, String base) {
        Recipe(String id, Group group, int tier, String item, int count, List<Cost> costs) {
            this(id, group, tier, item, count, costs, null);
        }
    }

    private static final String STEEL = own("steel");
    private static final String BARREL = own("gun_barrel");
    private static final String ACTION = own("gun_action");
    private static final String FABRIC = own("ballistic_fabric");
    private static final String PLANKS = "#minecraft:planks";
    private static final String WOOL = "#minecraft:wool";
    private static final String COPPER = "minecraft:copper_ingot";
    private static final String IRON = "minecraft:iron_ingot";
    private static final String GOLD = "minecraft:gold_ingot";
    private static final String DIAMOND = "minecraft:diamond";
    private static final String SCRAP = "minecraft:netherite_scrap";
    private static final String REDSTONE = "minecraft:redstone";
    private static final String GLASS = "minecraft:glass";
    private static final String AMETHYST = "minecraft:amethyst_shard";
    private static final String GUNPOWDER = "minecraft:gunpowder";
    private static final String LEATHER = "minecraft:leather";
    private static final String SAND = "#minecraft:sand";
    private static final String LEAVES = "#minecraft:leaves";
    private static final String STRING = "minecraft:string";
    private static final String CHARCOAL = "minecraft:charcoal";
    private static final String BLAZE = "minecraft:blaze_rod";

    private static final Map<String, Recipe> ALL = new LinkedHashMap<>();

    static {
        gun(1, Gun.NT9, 1, 1, 2);
        gun(1, Gun.PG12, 2, 1, 3, PLANKS, 4);
        gun(1, Gun.RV44, 1, 1, 4, PLANKS, 2);
        gun(1, Gun.LK30, 2, 1, 4, PLANKS, 6);
        gun(2, Gun.HM9, 1, 1, 6, GOLD, 2);
        gun(2, Gun.VX45, 1, 2, 7, DIAMOND, 1);
        gun(2, Gun.BARON, 1, 1, 5, DIAMOND, 1);
        gun(2, Gun.TK4, 2, 2, 8, DIAMOND, 2);
        gun(2, Gun.KZ47, 2, 2, 9, DIAMOND, 3, PLANKS, 6);
        gun(3, Gun.DM14, 3, 2, 9, DIAMOND, 4, SCRAP, 1, attachment(Attachment.Optic.SCOPE_2X.key()), 1);
        gun(3, Gun.KX338, 4, 2, 10, DIAMOND, 6, SCRAP, 2, attachment(Attachment.Optic.SCOPE_4X.key()), 1);
        gun(3, Gun.LT60, 3, 3, 13, DIAMOND, 4, SCRAP, 2);
        gun(3, Gun.YS12, 2, 3, 10, DIAMOND, 3, SCRAP, 1);
        gun(3, Gun.FS45, 2, 2, 9, DIAMOND, 3, SCRAP, 1, attachment(Attachment.Muzzle.SUPPRESSOR.key()), 1);
        gun(3, Gun.BL40, 2, 1, 8, SCRAP, 1, LEATHER, 2);
        gun(3, Gun.RK7, 3, 2, 11, SCRAP, 2, BLAZE, 2);

        ammo(1, Ammo.NINE_MM, 20, COPPER, 1, GUNPOWDER, 1);
        ammo(1, Ammo.SHELL, 6, IRON, 1, "minecraft:paper", 1, GUNPOWDER, 1);
        ammo(1, Ammo.HEAVY, 16, COPPER, 2, GUNPOWDER, 1);
        ammo(2, Ammo.NATO_556, 15, COPPER, 2, GUNPOWDER, 1);
        ammo(2, Ammo.WARSAW_762, 10, COPPER, 3, GUNPOWDER, 1);
        ammo(3, Ammo.MAGNUM_338, 5, COPPER, 2, STEEL, 1, GUNPOWDER, 2);
        ammo(3, Ammo.ROCKET, 1, STEEL, 3, "minecraft:tnt", 1);
        ammo(3, Ammo.GRENADE, 2, STEEL, 2, GUNPOWDER, 3, COPPER, 1);
        // Çeşitler sıradan mermiden yapılır: aynı sayıda mermi ve bir ek malzeme.
        for (Ammo ammo : Ammo.values()) {
            if (ammo.varied()) {
                int count = ALL.get(ammo.item()).count();
                int tier = Math.max(2, ALL.get(ammo.item()).tier());
                varied(tier, ammo, Round.AP, count, STEEL);
                varied(tier, ammo, Round.HOLLOW, count, COPPER);
                varied(tier, ammo, Round.TRACER, count, "minecraft:glowstone_dust");
            }
        }
        add(Group.AMMO, 1, own("ammo_box"), 1, STEEL, 3, LEATHER, 1);

        attach(2, "red_dot", STEEL, 1, GLASS, 2, REDSTONE, 1);
        attach(2, "holo", STEEL, 1, GLASS, 2, REDSTONE, 2, GOLD, 1);
        attach(2, "scope_2x", STEEL, 1, GLASS, 3, AMETHYST, 1);
        attach(2, "scope_4x", STEEL, 2, GLASS, 4, AMETHYST, 2);
        attach(3, "scope_8x", STEEL, 2, GLASS, 6, AMETHYST, 4, DIAMOND, 1);
        attach(3, "night_scope", STEEL, 2, GLASS, 4, AMETHYST, 2, "minecraft:glow_ink_sac", 2, REDSTONE, 4);
        attach(3, "thermal_scope", STEEL, 2, GLASS, 4, AMETHYST, 2, "minecraft:blaze_powder", 2, REDSTONE, 4, DIAMOND, 2);
        attach(2, "suppressor", STEEL, 3, WOOL, 2);
        attach(1, "compensator", STEEL, 3);
        attach(2, "extended", STEEL, 3, ACTION, 1);
        attach(2, "quick_draw", STEEL, 2, "minecraft:slime_ball", 1);
        attach(1, "vertical_grip", STEEL, 2, LEATHER, 1);
        attach(2, "laser_sight", STEEL, 1, REDSTONE, 2, AMETHYST, 1);

        for (BallisticSet.Piece piece : BallisticSet.Piece.values()) {
            add(Group.ARMOR, 2, own(BallisticSet.ONE.item(piece)), 1, STEEL, piece.steel, FABRIC, piece.fabric, DIAMOND, 1);
        }
        // Yükseltme: alt seviyenin parçası üst seviyeye döner, büyüleri ve yıpranması üstünde kalır.
        for (BallisticSet.Piece piece : BallisticSet.Piece.values()) {
            raise(2, piece, BallisticSet.ONE, BallisticSet.TWO, STEEL);
        }
        for (BallisticSet.Piece piece : BallisticSet.Piece.values()) {
            raise(3, piece, BallisticSet.TWO, BallisticSet.THREE, SCRAP);
        }

        add(Group.GEAR, 1, own(Bomb.MOLOTOV.item()), 1, "minecraft:glass_bottle", 1, CHARCOAL, 1, WOOL, 1);
        add(Group.GEAR, 2, own(Bomb.FRAG.item()), 2, STEEL, 2, GUNPOWDER, 4);
        add(Group.GEAR, 2, own(Bomb.FLASH.item()), 2, STEEL, 1, GUNPOWDER, 2, "minecraft:glowstone_dust", 2);
        add(Group.GEAR, 2, own(Bomb.SMOKE.item()), 2, STEEL, 1, GUNPOWDER, 1, "minecraft:sugar", 2, CHARCOAL, 1);
        add(Group.GEAR, 1, own("combat_knife"), 1, STEEL, 2, LEATHER, 1);
        add(Group.GEAR, 1, own("repair_kit"), 1, STEEL, 2, ACTION, 1, LEATHER, 1);
        add(Group.GEAR, 1, own("bandage"), 2, WOOL, 1, STRING, 1);
        add(Group.GEAR, 2, own("medkit"), 1, own("bandage"), 2, "minecraft:glistering_melon_slice", 1, IRON, 1, LEATHER, 1);
        add(Group.GEAR, 2, own("adrenaline"), 1, "minecraft:glass_bottle", 1, "minecraft:sugar", 2, "minecraft:blaze_powder", 1, REDSTONE, 1);
        add(Group.GEAR, 2, own("binoculars"), 1, STEEL, 2, GLASS, 2, AMETHYST, 1, REDSTONE, 1);
        add(Group.GEAR, 2, own("gas_mask"), 1, STEEL, 1, LEATHER, 2, GLASS, 1, CHARCOAL, 2);
        add(Group.GEAR, 3, own("night_goggles"), 1, STEEL, 2, LEATHER, 1, GLASS, 2, AMETHYST, 2, "minecraft:glow_ink_sac", 1, REDSTONE, 4);
        add(Group.GEAR, 1, own("camo_hood"), 1, FABRIC, 1, LEAVES, 4);
        add(Group.GEAR, 1, own("camo_jacket"), 1, FABRIC, 2, LEAVES, 8);
        add(Group.GEAR, 1, own("camo_trousers"), 1, FABRIC, 2, LEAVES, 6);
        add(Group.GEAR, 2, own("ammo_vest"), 1, FABRIC, 4, LEATHER, 4, STEEL, 2);
        add(Group.GEAR, 2, own("parachute"), 1, WOOL, 6, STRING, 6, LEATHER, 2);
        for (Paint paint : Paint.values()) {
            add(Group.GEAR, 1, own(paint.can()), 1, paint == Paint.NONE
                    ? new Object[] {"minecraft:iron_nugget", 3, "minecraft:clay_ball", 2} : new Object[] {"minecraft:iron_nugget", 3, paint.dye(), 1, paint.second(), 1});
        }

        add(Group.FIELD, 1, own("sandbag"), 4, SAND, 4, WOOL, 1, STRING, 2);
        add(Group.FIELD, 1, own("barbed_wire"), 4, STEEL, 1, IRON, 2);
        add(Group.FIELD, 1, own("gun_rack"), 1, PLANKS, 6, STEEL, 1);
        add(Group.FIELD, 1, own("ammo_crate"), 1, PLANKS, 6, STEEL, 2);
        add(Group.FIELD, 2, own("landmine"), 2, STEEL, 2, GUNPOWDER, 4, REDSTONE, 1);
        add(Group.FIELD, 3, own("remote_charge"), 2, STEEL, 1, GUNPOWDER, 5, REDSTONE, 2, "minecraft:slime_ball", 1);
        add(Group.FIELD, 3, own("detonator"), 1, STEEL, 1, COPPER, 1, REDSTONE, 3, "minecraft:stone_button", 1);
        add(Group.FIELD, 3, own("sentry_turret"), 1, STEEL, 12, BARREL, 2, ACTION, 2, REDSTONE, 8, "minecraft:observer", 1, DIAMOND, 2);

        add(Group.PART, 1, BARREL, 1, STEEL, 3);
        add(Group.PART, 1, ACTION, 1, STEEL, 2, REDSTONE, 1);
        add(Group.PART, 1, FABRIC, 1, WOOL, 2, "minecraft:iron_nugget", 1);
        // Boş kovan bakıra döner; sıradan mermide bakırın dörtte biri ile yarısı arası geri gelir.
        add("copper_from_casings", Group.PART, 1, COPPER, 1, own("casing"), 32);
    }

    private Bench() {
    }

    private static String own(String path) {
        return "barrelworks:" + path;
    }

    /** Eklenti eşyasının kimliği. */
    public static String attachment(String key) {
        return own("attach_" + key);
    }

    private static List<Cost> costs(Object... pairs) {
        List<Cost> costs = new ArrayList<>();
        for (int i = 0; i < pairs.length; i += 2) {
            costs.add(new Cost((String) pairs[i], (Integer) pairs[i + 1]));
        }
        return List.copyOf(costs);
    }

    private static void add(String id, Group group, int tier, String item, int count, Object... costs) {
        if (ALL.put(id, new Recipe(id, group, tier, item, count, costs(costs))) != null) {
            throw new IllegalStateException(id);
        }
    }

    private static void add(Group group, int tier, String item, int count, Object... costs) {
        add(item.substring(item.indexOf(':') + 1), group, tier, item, count, costs);
    }

    private static void gun(int tier, Gun gun, int barrel, int action, int steel, Object... extra) {
        List<Object> all = new ArrayList<>(List.of(BARREL, barrel, ACTION, action, STEEL, steel));
        all.addAll(List.of(extra));
        add(Group.GUN, tier, own("gun_" + gun.key()), 1, all.toArray());
    }

    private static void ammo(int tier, Ammo ammo, int count, Object... costs) {
        add(Group.AMMO, tier, own(ammo.item()), count, costs);
    }

    private static void varied(int tier, Ammo ammo, Round round, int count, String extra) {
        add(Group.AMMO, tier, own(round.item(ammo)), count, own(ammo.item()), count, extra, 1);
    }

    private static void raise(int tier, BallisticSet.Piece piece, BallisticSet from, BallisticSet to, String extra) {
        String id = to.item(piece);
        ALL.put(id, new Recipe(id, Group.ARMOR, tier, own(id), 1, costs(own(from.item(piece)), 1, extra, 2, DIAMOND, 2), own(from.item(piece))));
    }

    private static void attach(int tier, String key, Object... costs) {
        add(Group.ATTACHMENT, tier, attachment(key), 1, costs);
    }

    public static List<Recipe> all() {
        return List.copyOf(ALL.values());
    }

    public static List<Recipe> of(Group group) {
        return ALL.values().stream().filter(recipe -> recipe.group() == group).toList();
    }

    public static Recipe get(String id) {
        return ALL.get(id);
    }

    /** Tezgâhı bir üst kademeye çıkarmanın bedeli; en üst kademede boş. */
    public static List<Cost> upgrade(int tier) {
        return switch (tier) {
            case 1 -> costs(STEEL, 8, REDSTONE, 4, DIAMOND, 2);
            case 2 -> costs(STEEL, 8, BLAZE, 4, SCRAP, 2);
            default -> List.of();
        };
    }

    /** Eldeki malzemeyle tarif en çok kaç kez yapılır. */
    public static int times(List<Cost> costs, java.util.function.ToIntFunction<String> have) {
        int times = Integer.MAX_VALUE;
        for (Cost cost : costs) {
            times = Math.min(times, have.applyAsInt(cost.item()) / cost.count());
        }
        return costs.isEmpty() ? 0 : times;
    }
}
