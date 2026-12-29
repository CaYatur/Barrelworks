package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Vurulan hasarı gösteren hedef kuklası. Boyu ve isabet bölgeleri oyuncununkiyle aynıdır, ölmez. Üstüne zırh giydirilir
 * ve hasar ona göre azalır; zırhı yıpranmaz. Eğilip vurunca eşyalarıyla birlikte yerinden kalkar.
 */
public class TargetDummyEntity extends ArmorStand {
    /** Sayaç (üst bitler) | güç 0..15 | bölge; her isabette değişir ki istemci sallanmayı baştan oynatsın. */
    private static final EntityDataAccessor<Integer> HIT = SynchedEntityData.defineId(TargetDummyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HIT_YAW = SynchedEntityData.defineId(TargetDummyEntity.class, EntityDataSerializers.FLOAT);

    private int hitSeen;
    private int hitAt = -1000;
    private float total;
    private int totalTicks;

    public TargetDummyEntity(EntityType<? extends TargetDummyEntity> type, Level level) {
        super(type, level);
        this.setCustomNameVisible(true);
        this.setCustomName(Component.translatable("entity.barrelworks.target_dummy").withStyle(ChatFormatting.GOLD));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HIT, 0);
        builder.define(HIT_YAW, 0F);
    }

    /** Son isabetten beri geçen süre, tick; hiç vurulmadıysa -1. */
    public float sinceHit(float partial) {
        return hitSeen == 0 ? -1 : tickCount - hitAt + partial;
    }

    public HitZone hitZone() {
        return HitZone.values()[entityData.get(HIT) & 3];
    }

    /** Yatma açısı, derece. */
    public float hitPower() {
        return 6 + (entityData.get(HIT) >> 2 & 15) * 1.1F;
    }

    /** Merminin gittiği yön. */
    public float hitYaw() {
        return entityData.get(HIT_YAW);
    }

    private void react(ServerPlayer shooter, float damage, HitZone zone) {
        if (shooter != null) {
            entityData.set(HIT_YAW, (float) Math.toDegrees(Math.atan2(shooter.getX() - getX(), getZ() - shooter.getZ())));
        }
        int power = Math.clamp(Math.round(damage * (zone == HitZone.HEAD ? 1.6F : 1.2F)), 0, 15);
        int count = (entityData.get(HIT) >> 6) + 1 & 0xFFFF;
        entityData.set(HIT, Math.max(1, count) << 6 | power << 2 | zone.ordinal());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && entityData.get(HIT) != hitSeen) {
            // İlk görüşte eski isabet oynatılmaz.
            hitAt = tickCount < 3 ? -1000 : tickCount;
            hitSeen = entityData.get(HIT);
        }
        if (!level().isClientSide() && totalTicks > 0 && --totalTicks == 0) {
            total = 0;
            setCustomName(Component.translatable("entity.barrelworks.target_dummy").withStyle(ChatFormatting.GOLD));
        }
    }

    /**
     * İsabeti kuklanın üstüne ve ateş edenin ekranına yazar.
     *
     * @param damage     zırhtan geçen hasar
     * @param protection vurulan bölgedeki zırhın koruması, 0 zırhsız
     */
    void record(ServerPlayer shooter, float damage, double protection, HitZone zone) {
        react(shooter, damage, zone);
        total += damage;
        totalTicks = 60;
        ChatFormatting color = zone == HitZone.HEAD ? ChatFormatting.RED : zone == HitZone.BODY ? ChatFormatting.YELLOW : ChatFormatting.GRAY;
        MutableComponent label = Component.translatable("barrelworks.dummy.hit", GunText.zone(zone), GunText.number(damage), GunText.number(total))
                .withStyle(color, ChatFormatting.BOLD);
        if (protection > 0) {
            label.append(" ").append(Component.translatable("barrelworks.dummy.armor", Math.round(protection * 100)).withStyle(ChatFormatting.AQUA));
        }
        setCustomName(label);
        if (shooter != null) {
            shooter.sendOverlayMessage(label);
        }
        if (level() instanceof ServerLevel level) {
            double height = zone == HitZone.HEAD ? 1.58 : zone == HitZone.BODY ? 0.98 : 0.35;
            level.sendParticles(zone == HitZone.HEAD ? ParticleTypes.CRIT : ParticleTypes.ENCHANTED_HIT,
                    getX(), getY() + height, getZ(), zone == HitZone.HEAD ? 10 : 5, 0.2, 0.2, 0.2, 0.12);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 1.0F, zone == HitZone.HEAD ? 1.5F : 1.0F);
        }
    }

    /** Son isabetlerin toplamı; üç saniye vurulmayınca sıfırlanır. */
    public float total() {
        return total;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            discard();
            return true;
        }
        if (source.getEntity() instanceof ServerPlayer player && source.getDirectEntity() == player) {
            if (player.isShiftKeyDown() && player.mayBuild()) {
                pickUp(level, player);
                return true;
            }
            record(player, amount, 0, HitZone.BODY);
        }
        return false;
    }

    private void pickUp(ServerLevel level, ServerPlayer player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack worn = getItemBySlot(slot);
            if (!worn.isEmpty()) {
                spawnAtLocation(level, worn.copy());
                setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        if (!player.getAbilities().instabuild) {
            spawnAtLocation(level, new ItemStack(ModItems.TARGET_DUMMY.get()));
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        discard();
    }
}
