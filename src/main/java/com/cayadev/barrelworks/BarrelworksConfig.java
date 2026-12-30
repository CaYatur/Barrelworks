package com.cayadev.barrelworks;

import com.cayadev.barrelworks.core.Gun;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Sunucu ayarları oyuncuya kendiliğinden gider. İstemci ayarları kişiye özeldir. */
public final class BarrelworksConfig {
    private static final ModConfigSpec.Builder S = new ModConfigSpec.Builder();
    private static final ModConfigSpec.Builder C = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue DAMAGE = S.comment("Bütün silahların hasarı bununla çarpılır")
            .defineInRange("damage_multiplier", 1.0, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue BOSS_DAMAGE = S.comment("Mermi ve roketin bosslara (barrelworks:bosses etiketi) hasarı bununla çarpılır")
            .defineInRange("boss_damage", 0.35, 0.0, 10.0);
    public static final ModConfigSpec.BooleanValue BREAK_GLASS = S.comment("Mermi camı kırar")
            .define("bullets_break_glass", true);
    public static final ModConfigSpec.BooleanValue PIERCE_BLOCKS = S.comment("Mermi ağaç, yün ve yapraktan zayıflayarak geçer. Kapalıyken hepsinde durur")
            .define("bullets_pierce_blocks", true);
    public static final ModConfigSpec.BooleanValue ROCKET_BREAKS_BLOCKS = S.comment("RK-7 roketi blok kırar")
            .define("rocket_breaks_blocks", true);
    public static final ModConfigSpec.BooleanValue DROP_CASINGS = S.comment("Ateş edince yere boş kovan düşer")
            .define("drop_casings", true);
    public static final ModConfigSpec.BooleanValue GUN_WEAR = S.comment("Silahlar yıpranır ve ömürleri bitince (yüz şarjör) tezgâhta onarılana kadar tutukluk yapar")
            .define("gun_wear", true);
    public static final ModConfigSpec.BooleanValue BLEEDING = S.comment("Zırhtan sonra üç kalpten çok götüren mermi on saniye kanatır")
            .define("bleeding", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_DIMENSIONS = S
            .comment("Bu boyutlarda silahlar ateş etmez. Kule Savaşı'nın kendi silahları olduğu için arenası baştan listededir")
            .defineListAllowEmpty("disabled_dimensions", List.of("kulesavasi:arena"), () -> "minecraft:the_end",
                    value -> value instanceof String text && text.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"));

    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_GUNS = S
            .comment("Bu silahlar ateş etmez ve tezgâhta yapılmaz: nt9, baron, hm9, vx45, tk4, kz47, pg12, dm14, kx338, lt60, rk7, rv44, lk30, ys12, fs45, bl40, bt1, ct2")
            .defineListAllowEmpty("disabled_guns", List.of(), () -> "rk7", value -> value instanceof String text && Gun.parse(text) != null);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_ITEMS = S
            .comment("Bu eşyalar tezgâhta yapılmaz ve çalışmaz, örneğin: landmine, remote_charge, barbed_wire, parachute, night_goggles, camo_jacket (bütün kamuflaj), adrenaline, medkit")
            .defineListAllowEmpty("disabled_items", List.of(), () -> "landmine", value -> value instanceof String text && text.matches("[a-z0-9_]+"));
    public static final ModConfigSpec.DoubleValue ARMED_PILLAGERS = S.comment("Doğan yağmacıların ne kadarı silahlı olur, 0 kapatır")
            .defineInRange("armed_pillagers", 0.25, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue PILLAGER_DAMAGE = S.comment("Yağmacının mermisi, silahın hasarının bu kadarını vurur")
            .defineInRange("pillager_damage", 0.5, 0.0, 10.0);
    public static final ModConfigSpec.BooleanValue LOOT = S.comment("Yağmacı karakolunun sandıklarında mermi ve silah parçası çıkar, silahlı yağmacılar mermi düşürür")
            .define("loot", true);

    public static final ModConfigSpec.BooleanValue BOMBS = S.comment("Parça, sersemletici, sis bombası ve molotof atılabilir")
            .define("grenades", true);
    public static final ModConfigSpec.BooleanValue GRENADES_BREAK_BLOCKS = S.comment("Parça bombası ve BL-40'ın bombası blok kırar")
            .define("grenades_break_blocks", false);
    public static final ModConfigSpec.BooleanValue EXPLOSIVES_BREAK_BLOCKS = S.comment("Mayın ve uzaktan patlayıcı blok kırar")
            .define("mines_and_charges_break_blocks", false);
    public static final ModConfigSpec.BooleanValue TURRET_PLAYERS = S.comment("Nöbetçi taret, sahibi ve takımı dışındaki oyunculara da ateş eder")
            .define("turret_shoots_players", false);
    public static final ModConfigSpec.DoubleValue TURRET_DAMAGE = S.comment("Taretin mermisi, TK-4 hasarının bu kadarını vurur")
            .defineInRange("turret_damage", 0.5, 0.0, 10.0);

    public static final ModConfigSpec.IntValue AIM_SENSITIVITY = C
            .comment("Nişan alırken fare hızı, yüzde. 100: yakınlaşma ne olursa olsun ekrandaki hız aynı kalır")
            .defineInRange("aim_sensitivity", 100, 20, 1000);

    public static final ModConfigSpec SERVER = S.build();
    public static final ModConfigSpec CLIENT = C.build();

    private BarrelworksConfig() {
    }

    /** Sunucu bu silahı kapatmamış. Silah olmayan eşya (null) için true. */
    public static boolean enabled(Gun gun) {
        return gun == null || !DISABLED_GUNS.get().contains(gun.key());
    }

    /** Sunucu bu eşyayı kapatmamış. */
    public static boolean allowed(String item) {
        return !DISABLED_ITEMS.get().contains(item);
    }
}
