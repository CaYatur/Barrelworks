package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Gun;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Modun kendi katmanlı FPS ses paketi. Silah seslerini tools/silah/ses.py, ötekileri tools/gen_gun_sounds.py üretir. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Barrelworks.ID);

    // Yakın silah atışları
    public static final Supplier<SoundEvent> NT9 = sound("gun.nt9");
    public static final Supplier<SoundEvent> BT1 = sound("gun.bt1");
    public static final Supplier<SoundEvent> CT2 = sound("gun.ct2");
    public static final Supplier<SoundEvent> BARON = sound("gun.baron");
    public static final Supplier<SoundEvent> HM9 = sound("gun.hm9");
    public static final Supplier<SoundEvent> VX45 = sound("gun.vx45");
    public static final Supplier<SoundEvent> TK4 = sound("gun.tk4");
    public static final Supplier<SoundEvent> KZ47 = sound("gun.kz47");
    public static final Supplier<SoundEvent> PG12 = sound("gun.pg12");
    public static final Supplier<SoundEvent> DM14 = sound("gun.dm14");
    public static final Supplier<SoundEvent> KX338 = sound("gun.kx338");
    public static final Supplier<SoundEvent> LT60 = sound("gun.lt60");
    public static final Supplier<SoundEvent> RK7_FIRE = sound("gun.rk7_fire");

    public static final Supplier<SoundEvent> RV44 = sound("gun.rv44");
    public static final Supplier<SoundEvent> LK30 = sound("gun.lk30");
    public static final Supplier<SoundEvent> YS12 = sound("gun.ys12");
    public static final Supplier<SoundEvent> FS45 = sound("gun.fs45");
    public static final Supplier<SoundEvent> BL40_FIRE = sound("gun.bl40_fire");

    // Susturulmuş atışlar
    public static final Supplier<SoundEvent> SUPPRESSED_LIGHT = sound("gun.suppressed_light");
    public static final Supplier<SoundEvent> SUPPRESSED_RIFLE = sound("gun.suppressed_rifle");
    public static final Supplier<SoundEvent> SUPPRESSED_HEAVY = sound("gun.suppressed_heavy");

    // Uzak savaş alanı yankıları (32+ blok)
    public static final Supplier<SoundEvent> DISTANT_LIGHT = sound("gun.distant_light");
    public static final Supplier<SoundEvent> DISTANT_RIFLE = sound("gun.distant_rifle");
    public static final Supplier<SoundEvent> DISTANT_HEAVY = sound("gun.distant_heavy");

    // Mekanik doldurma & kontrol sesleri
    public static final Supplier<SoundEvent> MAG_OUT = sound("gun.mag_out");
    public static final Supplier<SoundEvent> MAG_IN = sound("gun.mag_in");
    public static final Supplier<SoundEvent> BOLT_PULL = sound("gun.bolt_pull");
    public static final Supplier<SoundEvent> BOLT_RELEASE = sound("gun.bolt_release");
    public static final Supplier<SoundEvent> SHOTGUN_SHELL = sound("gun.shotgun_shell");
    public static final Supplier<SoundEvent> SHOTGUN_PUMP = sound("gun.shotgun_pump");
    public static final Supplier<SoundEvent> FIRE_MODE_CLICK = sound("gun.fire_mode_click");
    public static final Supplier<SoundEvent> ATTACH_SNAP = sound("gun.attach_snap");
    public static final Supplier<SoundEvent> SHELL_CLINK = sound("gun.shell_clink");
    public static final Supplier<SoundEvent> RELOAD = sound("gun.reload");
    public static final Supplier<SoundEvent> EMPTY = sound("gun.empty");

    public static final Supplier<SoundEvent> LEVER = sound("gun.lever");
    public static final Supplier<SoundEvent> CYLINDER_OPEN = sound("gun.cylinder_open");
    public static final Supplier<SoundEvent> CYLINDER_CLOSE = sound("gun.cylinder_close");
    public static final Supplier<SoundEvent> SHELL_HULL = sound("gun.shell_hull");
    public static final Supplier<SoundEvent> DRAW = sound("gun.draw");

    // Atıştan sonra yayılan yankı
    public static final Supplier<SoundEvent> TAIL_LIGHT = sound("gun.tail_light");
    public static final Supplier<SoundEvent> TAIL_HEAVY = sound("gun.tail_heavy");
    public static final Supplier<SoundEvent> TAIL_INDOOR = sound("gun.tail_indoor");

    // Bombalar
    public static final Supplier<SoundEvent> GRENADE_PIN = sound("gun.grenade_pin");
    public static final Supplier<SoundEvent> GRENADE_BOUNCE = sound("gun.grenade_bounce");
    public static final Supplier<SoundEvent> FLASH_BANG = sound("gun.flash_bang");
    public static final Supplier<SoundEvent> FLASH_RING = sound("gun.flash_ring");
    public static final Supplier<SoundEvent> SMOKE_HISS = sound("gun.smoke_hiss");
    public static final Supplier<SoundEvent> MOLOTOV_SHATTER = sound("gun.molotov_shatter");

    // Eşyalar ve yere konanlar
    public static final Supplier<SoundEvent> KNIFE_BACK = sound("gun.knife_back");
    public static final Supplier<SoundEvent> MEDKIT = sound("gun.medkit");
    public static final Supplier<SoundEvent> ADRENALINE = sound("gun.adrenaline");
    public static final Supplier<SoundEvent> GOGGLES_ON = sound("gun.goggles_on");
    public static final Supplier<SoundEvent> GOGGLES_OFF = sound("gun.goggles_off");
    public static final Supplier<SoundEvent> MINE_ARM = sound("gun.mine_arm");
    public static final Supplier<SoundEvent> MINE_STEP = sound("gun.mine_step");
    public static final Supplier<SoundEvent> CHARGE_BEEP = sound("gun.charge_beep");
    public static final Supplier<SoundEvent> DETONATOR = sound("gun.detonator");
    public static final Supplier<SoundEvent> PARACHUTE = sound("gun.parachute");
    public static final Supplier<SoundEvent> PAINT = sound("gun.paint");
    public static final Supplier<SoundEvent> WIRE = sound("gun.wire");

    // Merminin çarptığı yüzey, yanından geçen ve seken mermi
    public static final Supplier<SoundEvent> IMPACT_STONE = sound("gun.impact_stone");
    public static final Supplier<SoundEvent> IMPACT_METAL = sound("gun.impact_metal");
    public static final Supplier<SoundEvent> IMPACT_WOOD = sound("gun.impact_wood");
    public static final Supplier<SoundEvent> IMPACT_SOFT = sound("gun.impact_soft");
    public static final Supplier<SoundEvent> IMPACT_GLASS = sound("gun.impact_glass");
    public static final Supplier<SoundEvent> WHIZ = sound("gun.whiz");
    public static final Supplier<SoundEvent> RICOCHET = sound("gun.ricochet");

    // İsabet işareti
    public static final Supplier<SoundEvent> HIT_BODY = sound("gun.hit_body");
    public static final Supplier<SoundEvent> HIT_HEADSHOT = sound("gun.hit_headshot");
    public static final Supplier<SoundEvent> HIT_KILL = sound("gun.hit_kill");

    private ModSounds() {
    }

    private static Supplier<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Barrelworks.id(name)));
    }

    public static SoundEvent of(Gun gun) {
        return of(gun, false);
    }

    public static SoundEvent of(Gun gun, boolean suppressed) {
        if (suppressed && gun.supportsSuppressor()) {
            return switch (gun) {
                case NT9, HM9, VX45 -> SUPPRESSED_LIGHT.get();
                case TK4, KZ47 -> SUPPRESSED_RIFLE.get();
                default -> SUPPRESSED_HEAVY.get();
            };
        }
        return switch (gun) {
            case NT9 -> NT9.get();
            case BARON -> BARON.get();
            case HM9 -> HM9.get();
            case VX45 -> VX45.get();
            case TK4 -> TK4.get();
            case KZ47 -> KZ47.get();
            case PG12 -> PG12.get();
            case DM14 -> DM14.get();
            case KX338 -> KX338.get();
            case LT60 -> LT60.get();
            case RK7 -> RK7_FIRE.get();
            case BT1 -> BT1.get();
            case CT2 -> CT2.get();
            case RV44 -> RV44.get();
            case LK30 -> LK30.get();
            case YS12 -> YS12.get();
            case FS45 -> FS45.get();
            case BL40 -> BL40_FIRE.get();
        };
    }

    public static SoundEvent distantOf(Gun gun) {
        return switch (gun) {
            case NT9, HM9, VX45, BT1, FS45, BL40 -> DISTANT_LIGHT.get();
            case TK4, KZ47, LT60, LK30 -> DISTANT_RIFLE.get();
            default -> DISTANT_HEAVY.get();
        };
    }
}
