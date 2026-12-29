package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.RangeScore;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Poligonda çıkan hedef: iki yana gider gelir, ilk isabette puanını yazıp kaybolur. Dünyayla kaydedilmez. */
public final class RangeTargetEntity extends TargetDummyEntity {
    private static final double SPEED = 0.06;
    private RangeBoardEntity board;
    private Vec3 middle = Vec3.ZERO;
    private Vec3 side = Vec3.ZERO;
    private double reach;
    private int age;
    /** Vurulduktan sonra yatıp kaybolana kadar kalan tick; vurulmadıysa -1. */
    private int down = -1;

    public RangeTargetEntity(EntityType<? extends RangeTargetEntity> type, Level level) {
        super(type, level);
        setCustomNameVisible(false);
        setNoGravity(true);
    }

    public static RangeTargetEntity raise(ServerLevel level, RangeBoardEntity board, Vec3 foot, Vec3 side, double reach) {
        RangeTargetEntity target = new RangeTargetEntity(ModEntities.RANGE_TARGET.get(), level);
        target.board = board;
        target.middle = foot;
        target.side = side;
        target.reach = reach;
        target.age = level.getRandom().nextInt(40);
        target.setPos(target.at());
        Vec3 to = Vec3.atCenterOf(board.getBlockPos()).subtract(foot);
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        target.setYRot(yaw);
        target.setYBodyRot(yaw);
        target.setYHeadRot(yaw);
        level.addFreshEntity(target);
        level.sendParticles(ParticleTypes.POOF, foot.x, foot.y + 0.9, foot.z, 8, 0.2, 0.5, 0.2, 0.02);
        return target;
    }

    private Vec3 at() {
        return reach <= 0 ? middle : middle.add(side.scale(Math.sin(age * SPEED / reach) * reach));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        if (board == null || board.isRemoved() || !board.running()) {
            discard();
            return;
        }
        if (down >= 0) {
            if (down-- == 0) {
                ((ServerLevel) level()).sendParticles(ParticleTypes.POOF, getX(), getY() + 0.9, getZ(), 12, 0.25, 0.5, 0.25, 0.03);
                discard();
            }
            return;
        }
        age++;
        setPos(at());
        if (tickCount > RangeScore.STAY) {
            discard();
        }
    }

    @Override
    void record(ServerPlayer shooter, float damage, double protection, HitZone zone) {
        if (down >= 0 || board == null) {
            return;
        }
        super.record(shooter, damage, protection, zone);
        down = 7;
        if (shooter != null) {
            board.scored(shooter, zone, shooter.position().distanceTo(position()));
        }
    }

    /** Zırh giydirilmez: hedef kaybolunca eşya da kaybolurdu. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 at) {
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Yumrukla puan alınmaz, eğilip yerinden sökülmez.
        return source.getDirectEntity() == null && super.hurtServer(level, source, amount);
    }
}
