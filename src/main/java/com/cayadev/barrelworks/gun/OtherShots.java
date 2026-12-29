package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Round;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Oyuncu olmayanların atışı: silahlı yağmacı ve nöbetçi taret. Yol, zırh ve hasar oyuncununkiyle aynıdır. */
public final class OtherShots {
    private OtherShots() {
    }

    /**
     * @param shooter ateş eden canlı, taretse null
     * @param muzzle  alevin çıktığı yer
     * @param spread  sapmanın yarıçapı, derece
     * @param factor  silahın hasarının işleyen payı
     * @param heads   kafa isabeti fazladan vurur mu
     * @param spares  merminin içinden geçtikleri
     * @return değen mermi sayısı
     */
    public static int fire(ServerLevel level, LivingEntity shooter, Gun gun, Vec3 eye, Vec3 look, Vec3 muzzle, double spread, double factor, boolean heads, Predicate<Entity> spares) {
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 up = right.cross(look);
        Map<Entity, Strike> strikes = new LinkedHashMap<>();
        Vec3 end = eye.add(look.scale(24));
        for (int i = 0; i < gun.pellets(); i++) {
            double angle = level.getRandom().nextDouble() * Math.PI * 2;
            double radius = Math.tan(Math.toRadians(spread)) * Math.sqrt(level.getRandom().nextDouble());
            Vec3 dir = look.add(right.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius)).normalize();
            List<BlockHitResult> marks = new ArrayList<>(2);
            Ballistics.ShotHit hit = Ballistics.trace(level, shooter, spares, gun, Round.BALL, eye, dir, Map.of(), marks);
            if (i == 0) {
                end = hit.end();
            }
            marks.forEach(mark -> Guns.mark(level, null, gun, mark));
            if (hit.target() != null) {
                double protection = hit.target() instanceof LivingEntity living ? ArmorValues.protection(living, hit.zone()) : 0;
                double damage = DamageTable.bullet(gun, hit.distance(), hit.zone() == HitZone.HEAD && !heads ? HitZone.BODY : hit.zone()) * hit.penetration() * Round.BALL.passes(gun.ammo(), protection) * factor;
                strikes.computeIfAbsent(hit.target(), key -> new Strike()).add(damage, protection, hit.distance(), hit.zone(), dir);
            }
        }
        DamageSource source = Guns.source(level, Guns.BULLET, shooter, shooter);
        int hits = 0;
        for (Map.Entry<Entity, Strike> entry : strikes.entrySet()) {
            Strike strike = entry.getValue();
            float damage = (float) Guns.scaled(entry.getKey(), strike.damage);
            hits += strike.hits;
            if (entry.getKey() instanceof TargetDummyEntity dummy) {
                dummy.record(null, damage, strike.protection / strike.hits, strike.zone());
            } else if (entry.getKey() instanceof LivingEntity victim) {
                strike.land(level, source, gun, victim, damage, eye);
            } else {
                entry.getKey().hurtServer(level, source, damage);
            }
        }
        Guns.shotFx(level, shooter == null ? -1 : shooter.getId(), gun, false, false, 192, muzzle, end);
        return hits;
    }
}
