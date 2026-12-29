package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.BallisticsMath;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.ModSounds;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Silahlı yağmacılar: karakolda, devriyede ve baskında doğan yağmacıların bir kısmı arbalet yerine silah taşır. Canlı
 * oyunun kendi yağmacısıdır, yalnız elindeki ve saldırısı değişir. Kısa taramalar yapar, sapması oyuncununkinden çoktur.
 */
public final class ArmedPillagers {
    /** Silah, ne sıklıkta çıktığı ve bir taramada attığı mermi. */
    private record Kit(Gun gun, int weight, int burst) {
    }

    private static final List<Kit> KITS = List.of(new Kit(Gun.NT9, 35, 3), new Kit(Gun.HM9, 25, 5), new Kit(Gun.PG12, 20, 1), new Kit(Gun.KZ47, 20, 3));

    private static final String ROLLED = "barrelworks_armed";

    private ArmedPillagers() {
    }

    private static Kit kit(Gun gun) {
        return KITS.stream().filter(kit -> kit.gun() == gun).findFirst().orElse(new Kit(gun, 0, 3));
    }

    public static void arm(Pillager pillager, Gun gun) {
        pillager.setItemSlot(EquipmentSlot.MAINHAND, GunItem.full(gun));
        // Hazır silah düşmez; mermi ve parça düşer.
        pillager.setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    private static Gun pick(RandomSource random) {
        int left = random.nextInt(100);
        for (Kit kit : KITS) {
            left -= kit.weight();
            if (left < 0) {
                return kit.gun();
            }
        }
        return Gun.NT9;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Pillager pillager)) {
            return;
        }
        // Devriyenin "on bloğa gelene kadar bekle" davranışından önce gelir: silahın menzili arbaletten uzundur.
        pillager.goalSelector.addGoal(1, new ShootGoal(pillager));
        // Karar canlı başına bir kez verilir; portaldan geçen yağmacı yeniden silahlanmaz.
        boolean fresh = !event.loadedFromDisk() && !pillager.getPersistentData().getBooleanOr(ROLLED, false);
        pillager.getPersistentData().putBoolean(ROLLED, true);
        if (fresh && GunItem.of(pillager.getMainHandItem()) == null && pillager.getRandom().nextDouble() < BarrelworksConfig.ARMED_PILLAGERS.get()) {
            Gun gun = pick(pillager.getRandom());
            if (BarrelworksConfig.enabled(gun)) {
                arm(pillager, gun);
            }
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Pillager pillager) || !BarrelworksConfig.LOOT.get()) {
            return;
        }
        Gun gun = GunItem.of(pillager.getMainHandItem());
        if (gun == null) {
            return;
        }
        RandomSource random = pillager.getRandom();
        drop(event, ModItems.ammo(gun.ammo()), gun.weaponClass() == Gun.WeaponClass.SHOTGUN ? 2 + random.nextInt(4) : 4 + random.nextInt(9));
        if (random.nextInt(4) == 0) {
            drop(event, List.of(ModItems.STEEL.get(), ModItems.GUN_BARREL.get(), ModItems.GUN_ACTION.get()).get(random.nextInt(3)), 1);
        }
    }

    private static void drop(LivingDropsEvent event, ItemLike item, int count) {
        LivingEntity from = event.getEntity();
        event.getDrops().add(new ItemEntity(from.level(), from.getX(), from.getY() + 0.3, from.getZ(), new ItemStack(item, count)));
    }

    /** Görünce yaklaşır, durup nişan alır, kısa kısa tarar, şarjörü bitince doldurur. */
    private static final class ShootGoal extends Goal {
        private static final double NEAR = 18 * 18;
        private final Pillager mob;
        private int seen;
        private int wait;
        private int burst;
        private int left;
        private int path;

        ShootGoal(Pillager mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private Gun gun() {
            return GunItem.of(mob.getMainHandItem());
        }

        @Override
        public boolean canUse() {
            return gun() != null && mob.getTarget() != null && mob.getTarget().isAlive() && !mob.hasEffect(MobEffects.BLINDNESS);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            mob.setAggressive(true);
            left = gun().clip();
            wait = 20 + mob.getRandom().nextInt(15);
            burst = 0;
        }

        @Override
        public void stop() {
            mob.setAggressive(false);
            seen = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            Gun gun = gun();
            if (target == null || gun == null) {
                return;
            }
            boolean clear = mob.getSensing().hasLineOfSight(target) && !Smoke.hides((ServerLevel) mob.level(), mob.getEyePosition(), target.getEyePosition());
            seen = clear ? seen + 1 : 0;
            mob.getLookControl().setLookAt(target, 30, 30);
            boolean near = mob.distanceToSqr(target) < (gun.weaponClass() == Gun.WeaponClass.SHOTGUN ? 81 : NEAR);
            if (near && clear) {
                mob.getNavigation().stop();
            } else if (--path <= 0) {
                path = 20;
                mob.getNavigation().moveTo(target, 1);
            }
            if (wait > 0) {
                wait--;
                return;
            }
            if (!near || seen < 8) {
                burst = 0;
                return;
            }
            Kit kit = kit(gun);
            shoot(gun, target);
            burst++;
            left--;
            if (left <= 0) {
                left = gun.clip();
                burst = 0;
                wait = gun.emptyReloadTicks() + 10;
                mob.level().playSound(null, mob.blockPosition(), ModSounds.MAG_OUT.get(), SoundSource.HOSTILE, 0.8F, 1);
            } else if (burst >= kit.burst()) {
                burst = 0;
                wait = 28 + mob.getRandom().nextInt(25);
            } else {
                wait = (int) Math.max(2, Math.round(gun.ticksPerShot())) + (gun.sidearm() ? 5 : 0);
            }
        }

        private void shoot(Gun gun, LivingEntity target) {
            ServerLevel level = (ServerLevel) mob.level();
            Vec3 eye = mob.getEyePosition();
            double distance = eye.distanceTo(target.position());
            // Göğse nişan alır, düşüşü bilir; hareket edeni kaçırır.
            Vec3 at = target.position().add(0, target.getBbHeight() * 0.62 + BallisticsMath.gravityDropAtDistance(gun, distance), 0);
            Vec3 look = at.subtract(eye).normalize();
            double steady = switch (level.getDifficulty()) {
                case HARD -> 1.6;
                case NORMAL -> 2.4;
                default -> 3.2;
            };
            double run = Math.min(1, target.position().subtract(target.xOld, target.yOld, target.zOld).horizontalDistance() / 0.28);
            double spread = gun.pellets() > 1 ? 5 : steady * (1 + run);
            Vec3 muzzle = eye.add(look.scale(0.9)).add(0, -0.25, 0);
            // Kafaya denk gelen mermi de gövde kadar vurur: görmediğin bir yerden tek taramada ölünmesin.
            OtherShots.fire(level, mob, gun, eye, look, muzzle, spread, BarrelworksConfig.PILLAGER_DAMAGE.get(), false, entity -> mob.isAlliedTo(entity));
        }
    }
}
