package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.RangeScore;
import com.cayadev.barrelworks.core.RangeScore.Entry;
import com.cayadev.barrelworks.gun.GunText;
import com.cayadev.barrelworks.gun.RangeTargetEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Poligonun sıralaması ve süren atış. Sıralama dünyayla kaydedilir, süren atış kaydedilmez. */
public final class RangeBoardEntity extends BlockEntity {
    private List<Entry> best = List.of();
    /** Başlamadan önce eksi, sürerken geçen tick; duruyorken {@link #IDLE}. */
    private int time = IDLE;
    private static final int IDLE = Integer.MIN_VALUE;
    private int points;
    private UUID shooter;
    private final List<RangeTargetEntity> targets = new ArrayList<>();
    /** Ekranda görünen kalan saniye; duruyorken -1. */
    private int shown = -1;

    public RangeBoardEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.RANGE_BOARD_ENTITY.get(), pos, state);
    }

    public List<Entry> best() {
        return best;
    }

    public int points() {
        return points;
    }

    /** @return kalan saniye, duruyorken -1 */
    public int left() {
        return shown;
    }

    public boolean running() {
        return time != IDLE;
    }

    public List<RangeTargetEntity> targets() {
        return targets;
    }

    void use(ServerPlayer player) {
        if (!running()) {
            time = -RangeScore.COUNTDOWN;
            points = 0;
            shooter = player.getUUID();
            player.sendOverlayMessage(Component.translatable("barrelworks.range.ready").withStyle(ChatFormatting.GOLD));
            share(RangeScore.LENGTH / 20);
        } else if (player.getUUID().equals(shooter)) {
            // İkinci sağ tık atışı bırakır, puan yazılmaz.
            stop();
        } else {
            player.sendOverlayMessage(Component.translatable("barrelworks.range.busy").withStyle(ChatFormatting.RED));
        }
    }

    private void stop() {
        time = IDLE;
        shooter = null;
        targets.forEach(RangeTargetEntity::discard);
        targets.clear();
        share(-1);
    }

    static void tick(Level world, BlockPos pos, BlockState state, RangeBoardEntity board) {
        if (!board.running() || !(world instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(board.shooter);
        if (player == null || player.level() != level || !player.isAlive() || player.distanceToSqr(Vec3.atCenterOf(pos)) > 24 * 24) {
            board.stop();
            return;
        }
        board.time++;
        if (board.time < 0) {
            if (-board.time % 20 == 0) {
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.BLOCKS, 1, 1);
            }
            return;
        }
        if (board.time == 0) {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1, 1.5F);
        }
        if (board.time >= RangeScore.LENGTH) {
            board.finish(level, player);
            return;
        }
        board.targets.removeIf(RangeTargetEntity::isRemoved);
        if (board.targets.size() < RangeScore.TARGETS && board.time % 5 == 0) {
            board.raise(level, player);
        }
        if (board.time % 20 == 0) {
            board.share((RangeScore.LENGTH - board.time) / 20);
            player.sendOverlayMessage(Component.translatable("barrelworks.range.status", board.shown, board.points));
        }
    }

    /** Arka tarafta, atış yapanın görebildiği boş bir yere hedef çıkarır; bulamazsa bir sonraki sefere dener. */
    private void raise(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.getRandom();
        Direction away = getBlockState().getValue(RangeBoardBlock.FACING).getOpposite();
        Vec3 ahead = Vec3.atLowerCornerOf(away.getUnitVec3i());
        Vec3 side = Vec3.atLowerCornerOf(away.getClockWise().getUnitVec3i());
        for (int attempt = 0; attempt < 12; attempt++) {
            double distance = RangeScore.NEAREST + random.nextDouble() * (RangeScore.FARTHEST - RangeScore.NEAREST);
            double across = (random.nextDouble() * 2 - 1) * (2 + distance * 0.2);
            Vec3 at = Vec3.atBottomCenterOf(worldPosition).add(ahead.scale(distance)).add(side.scale(across));
            BlockPos ground = stand(level, BlockPos.containing(at));
            if (ground == null) {
                continue;
            }
            Vec3 foot = Vec3.atBottomCenterOf(ground);
            if (targets.stream().anyMatch(other -> other.distanceToSqr(foot) < 4)
                    || level.clip(new ClipContext(player.getEyePosition(), foot.add(0, 1.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) {
                continue;
            }
            RangeTargetEntity target = RangeTargetEntity.raise(level, this, foot, side, random.nextInt(3) == 0 ? 0 : reach(level, ground, away.getClockWise()));
            targets.add(target);
            return;
        }
    }

    private static @Nullable BlockPos stand(ServerLevel level, BlockPos near) {
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos pos = near.above(dy);
            if (free(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                && level.getFluidState(pos).isEmpty();
    }

    /** Hedefin iki yana çarpmadan gidebileceği yol, blok. */
    private static double reach(ServerLevel level, BlockPos pos, Direction side) {
        int reach = 0;
        while (reach < 2 && free(level, pos.relative(side, reach + 1)) && free(level, pos.relative(side, -reach - 1))) {
            reach++;
        }
        return reach;
    }

    /** Vurulan hedef yazdırır. Yalnız başlatanın atışı sayılır. */
    public void scored(ServerPlayer player, HitZone zone, double distance) {
        if (!running() || time < 0 || !player.getUUID().equals(shooter)) {
            return;
        }
        int won = RangeScore.points(zone, distance);
        points += won;
        share(shown);
        player.sendOverlayMessage(Component.translatable("barrelworks.range.hit", won, GunText.zone(zone), points).withStyle(zone == HitZone.HEAD ? ChatFormatting.RED : ChatFormatting.YELLOW));
    }

    private void finish(ServerLevel level, ServerPlayer player) {
        int place = !record(player.getScoreboardName(), points) ? 0 : best.stream().map(Entry::name).toList().indexOf(player.getScoreboardName()) + 1;
        player.sendSystemMessage(place > 0 ? Component.translatable("barrelworks.range.placed", points, place).withStyle(ChatFormatting.GOLD)
                : Component.translatable("barrelworks.range.over", points));
        level.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1, 1);
        stop();
    }

    /** @return panoda yer değiştirdi mi */
    public boolean record(String name, int won) {
        List<Entry> before = best;
        best = RangeScore.add(best, name, won);
        setChanged();
        return best != before;
    }

    private void share(int seconds) {
        shown = seconds;
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void setRemoved() {
        if (running() && level != null && !level.isClientSide()) {
            targets.forEach(RangeTargetEntity::discard);
            targets.clear();
            time = IDLE;
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("count", best.size());
        for (int i = 0; i < best.size(); i++) {
            output.putString("name" + i, best.get(i).name());
            output.putInt("points" + i, best.get(i).points());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        List<Entry> read = new ArrayList<>();
        for (int i = 0; i < Math.min(RangeScore.KEPT, input.getIntOr("count", 0)); i++) {
            read.add(new Entry(input.getStringOr("name" + i, "?"), input.getIntOr("points" + i, 0)));
        }
        best = List.copyOf(read);
        if (level == null || level.isClientSide()) {
            shown = input.getIntOr("left", -1);
            points = input.getIntOr("points", 0);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putInt("left", shown);
        tag.putInt("points", points);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
