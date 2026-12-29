package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.compat.Noises;
import com.cayadev.barrelworks.core.BallisticsMath;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.Cover;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.Round;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Merminin yolu: yerçekimiyle eğilen iz adım adım taranır, cam kırılır, ağaç ve yaprak gibi bloklar delinir ({@link Cover}).
 * Oyuncular, ateş edenin ekranında oldukları yerde vurulur (gecikme kadar eski kutuları).
 */
final class Ballistics {
    private static final int STEPS = 8;
    /** Kafa ve bacak bölgesi olan canlılar: insan biçimliler, golemler, creeper, enderman. Ötekilerin her yeri gövdedir. */
    static final TagKey<EntityType<?>> ZONED = TagKey.create(Registries.ENTITY_TYPE, Barrelworks.id("has_hit_zones"));
    /** Merminin ayarla azaltılan hasarı vurduğu bosslar. */
    static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, Barrelworks.id("bosses"));

    /** Merminin zayıflayarak geçtiği bloklar, bkz. {@link Cover}. */
    private static final TagKey<Block> THIN = TagKey.create(Registries.BLOCK, Barrelworks.id("cover_thin"));
    private static final TagKey<Block> CLOTH = TagKey.create(Registries.BLOCK, Barrelworks.id("cover_cloth"));
    private static final TagKey<Block> WOOD = TagKey.create(Registries.BLOCK, Barrelworks.id("cover_wood"));

    /** @param target vurulan varlık, yoksa null */
    record ShotHit(Vec3 end, double distance, double penetration, Entity target, HitZone zone) {
    }

    private Ballistics() {
    }

    static boolean tagged(Entity entity, TagKey<EntityType<?>> tag) {
        return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType()).is(tag);
    }

    /**
     * @param shooter ateş eden; taret gibi canlı olmayanlarda null
     * @param spares  merminin zarar vermeden içinden geçtikleri
     * @param seen  her oyuncunun, ateş edenin gördüğü andaki kutusu
     * @param marks merminin iz bıraktığı yüzeyler buraya eklenir
     */
    static ShotHit trace(ServerLevel level, LivingEntity shooter, Predicate<Entity> spares, Gun gun, Round round, Vec3 eye, Vec3 dir, Map<UUID, AABB> seen, List<BlockHitResult> marks) {
        double step = gun.range() / (double) STEPS;
        double power = round.power(gun.ammo());
        double spent = 0;
        Vec3 from = eye;
        for (int s = 1; s <= STEPS; s++) {
            Vec3 to = eye.add(dir.scale(s * step)).add(0, -BallisticsMath.gravityDropAtDistance(gun, s * step), 0);
            if (!loaded(level, from, to)) {
                return new ShotHit(from, eye.distanceTo(from), Cover.left(power, spent), null, HitZone.BODY);
            }
            Vec3 way = to.subtract(from).normalize();
            // Delinen her blok yolu kısaltır; sınır yalnız sonsuz döngüye karşı.
            for (int blocks = 0; blocks < 24; blocks++) {
                BlockHitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter == null ? CollisionContext.empty() : CollisionContext.of(shooter)));
                boolean open = wall.getType() == HitResult.Type.MISS;
                double left = Cover.left(power, spent);
                ShotHit hit = entity(level, shooter, spares, eye, from, open ? to : wall.getLocation(), left, seen);
                if (hit != null) {
                    return hit;
                }
                if (open) {
                    break;
                }
                Vec3 at = wall.getLocation();
                BlockState state = level.getBlockState(wall.getBlockPos());
                if (glass(state)) {
                    if (!shatter(level, shooter, wall.getBlockPos(), state)) {
                        level.playSound(null, wall.getBlockPos(), Noises.glassHit(), SoundSource.BLOCKS, 0.7F, 1.2F);
                        marks.add(wall);
                        return new ShotHit(at, eye.distanceTo(at), left, null, HitZone.BODY);
                    }
                    from = at;
                    continue;
                }
                marks.add(wall);
                Vec3 out = exit(level, wall.getBlockPos(), state, at, way);
                spent += cover(state).cost(at.distanceTo(out));
                if (Cover.left(power, spent) <= 0 || at.distanceTo(eye) >= gun.range()) {
                    return new ShotHit(at, eye.distanceTo(at), 0, null, HitZone.BODY);
                }
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), out.x, out.y, out.z, 6, 0.05, 0.05, 0.05, 0.08);
                from = out;
            }
            from = to;
        }
        return new ShotHit(from, gun.range(), Cover.left(power, spent), null, HitZone.BODY);
    }

    /**
     * Yolun üstündeki bölgeler yüklü mü. Yüklü olmayan yere bakmak sunucuya orayı o anda ürettirir ve oyunu dondururdu;
     * mermi görünen dünyanın ucunda biter.
     */
    static boolean loaded(ServerLevel level, Vec3 from, Vec3 to) {
        double length = to.subtract(from).horizontalDistance();
        int parts = (int) Math.ceil(length / 8) + 1;
        for (int i = 0; i <= parts; i++) {
            if (!level.isLoaded(BlockPos.containing(from.lerp(to, i / (double) parts)))) {
                return false;
            }
        }
        return true;
    }

    /** Merminin bloktan çıktığı nokta: aynı çizgi arkadan öne doğru yeniden bakılır. */
    private static Vec3 exit(ServerLevel level, BlockPos pos, BlockState state, Vec3 at, Vec3 way) {
        BlockHitResult back = state.getCollisionShape(level, pos).clip(at.add(way.scale(1.8)), at, pos);
        return (back == null ? at.add(way.scale(0.05)) : back.getLocation()).add(way.scale(0.002));
    }

    private static Cover cover(BlockState state) {
        if (!BarrelworksConfig.PIERCE_BLOCKS.get()) {
            return Cover.HARD;
        }
        return state.is(THIN) ? Cover.LEAVES : state.is(CLOTH) ? Cover.CLOTH : state.is(WOOD) ? Cover.WOOD : Cover.HARD;
    }

    /** Camı, oyuncu onu eliyle kırabiliyorsa kırar: macera modu, korumalı bölge ve başka modların koruması geçerlidir. */
    private static boolean shatter(ServerLevel level, LivingEntity by, BlockPos pos, BlockState state) {
        if (!(by instanceof ServerPlayer shooter)) {
            // Yağmacının mermisi, canlıların blok bozmasına izin veren oyun kuralına uyar; taret cam kırmaz.
            return by instanceof Mob mob && BarrelworksConfig.BREAK_GLASS.get() && net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, mob)
                    && level.destroyBlock(pos, false, mob);
        }
        if (!BarrelworksConfig.BREAK_GLASS.get() || !level.mayInteract(shooter, pos)
                || shooter.blockActionRestricted(level, pos, shooter.gameMode.getGameModeForPlayer())
                || NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, shooter)).isCanceled()) {
            return false;
        }
        return level.destroyBlock(pos, false, shooter);
    }

    /** Bu parçada mermiye en yakın varlık. */
    private static ShotHit entity(ServerLevel level, LivingEntity shooter, Predicate<Entity> spares, Vec3 eye, Vec3 from, Vec3 to, double left, Map<UUID, AABB> seen) {
        double best = from.distanceToSqr(to) + 1e-6;
        Entity target = null;
        AABB hitBox = null;
        Vec3 at = to;
        for (ServerPlayer player : level.players()) {
            // Takım arkadaşı ve PvP kapalıyken herkes: mermi içinden geçer.
            if (player == shooter || !player.isAlive() || player.isSpectator() || player.isCreative() || spares.test(player)
                    || shooter instanceof ServerPlayer own && !own.canHarmPlayer(player)) {
                continue;
            }
            AABB box = seen.getOrDefault(player.getUUID(), player.getBoundingBox()).inflate(0.10);
            Optional<Vec3> clip = box.contains(from) ? Optional.of(from) : box.clip(from, to);
            if (clip.isPresent() && from.distanceToSqr(clip.get()) < best) {
                best = from.distanceToSqr(clip.get());
                target = player;
                hitBox = box;
                at = clip.get();
            }
        }
        for (Entity entity : level.getEntities(shooter, new AABB(from, to).inflate(1), Ballistics::shootable)) {
            if (shooter != null && entity.isPassengerOfSameVehicle(shooter) || spares.test(entity)) {
                continue;
            }
            AABB box = entity.getBoundingBox().inflate(0.10);
            Optional<Vec3> clip = box.contains(from) ? Optional.of(from) : box.clip(from, to);
            if (clip.isPresent() && from.distanceToSqr(clip.get()) < best) {
                best = from.distanceToSqr(clip.get());
                target = entity;
                hitBox = box;
                at = clip.get();
            }
        }
        if (target == null) {
            return null;
        }
        HitZone zone = tagged(target, ZONED) ? BallisticsMath.classifyHitZone(hitBox.minY, hitBox.maxY, at.y) : HitZone.BODY;
        return new ShotHit(at, eye.distanceTo(at), left, target, zone);
    }

    private static boolean shootable(Entity entity) {
        return !(entity instanceof ServerPlayer) && entity.isAlive() && entity.isPickable()
                && (entity instanceof LivingEntity || entity instanceof PartEntity<?> || entity instanceof EndCrystal);
    }

    private static boolean glass(BlockState state) {
        return state.is(Blocks.GLASS)
                || state.is(Blocks.GLASS_PANE)
                || state.is(Blocks.TINTED_GLASS)
                || state.getBlock() instanceof StainedGlassBlock
                || state.getBlock() instanceof StainedGlassPaneBlock
                || state.getBlock() instanceof TransparentBlock && state.getBlock().getExplosionResistance() <= 0.5F;
    }
}
