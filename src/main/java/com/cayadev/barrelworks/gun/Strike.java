package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.effect.ModEffects;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Bir atışın tek hedefe değen bütün mermileri. Oyuncunun, yağmacının ve taretin mermisi aynı yoldan işler. */
final class Strike {
    double damage;
    double protection;
    int hits;
    private int heads;
    private double distance;
    private Vec3 direction;
    private final Set<HitZone> zones = EnumSet.noneOf(HitZone.class);

    void add(double damage, double protection, double distance, HitZone zone, Vec3 direction) {
        this.damage += damage;
        this.protection += protection;
        this.distance = distance;
        this.direction = direction;
        hits++;
        heads += zone == HitZone.HEAD ? 1 : 0;
        zones.add(zone);
    }

    HitZone zone() {
        return heads * 2 >= hits && heads > 0 ? HitZone.HEAD : zones.contains(HitZone.BODY) ? HitZone.BODY : zones.iterator().next();
    }

    /**
     * Hasarı ve arkasından gelenleri uygular: kanama, zırhın yıpranması, saçmanın itmesi, vurulana ateşin yönü.
     *
     * @return hedef gerçekten hasar aldı mı
     */
    boolean land(ServerLevel level, DamageSource source, Gun gun, LivingEntity victim, float amount, Vec3 from) {
        // Her mermi işler; merminin kendisi de sonraki kılıç darbesine karşı koruma vermez.
        var cooldown = victim.damageCooldownTime;
        victim.damageCooldownTime = 0;
        float before = victim.getHealth();
        boolean hurt = victim.hurtServer(level, source, amount);
        victim.damageCooldownTime = cooldown;
        if (!hurt) {
            return false;
        }
        ModEffects.wound(victim, before - victim.getHealth());
        zones.forEach(zone -> ArmorValues.wear(victim, zone, level.getGameTime()));
        // Tarama hedefi yerine çivilemesin diye yalnız yakındaki pompalı iter, değen saçma kadar.
        if (gun.weaponClass() == Gun.WeaponClass.SHOTGUN && distance < gun.nearBlocks()) {
            double push = 0.65 * hits / gun.pellets();
            victim.push(direction.x * push, 0.08, direction.z * push);
            victim.syncVelocity = true;
        }
        if (victim instanceof ServerPlayer player) {
            Guns.hurtFrom(player, from, amount);
        }
        boolean head = zone() == HitZone.HEAD;
        level.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY(head ? 0.9 : 0.55), victim.getZ(), head ? 10 : 5, 0.25, 0.25, 0.25, 0.12);
        return true;
    }
}
