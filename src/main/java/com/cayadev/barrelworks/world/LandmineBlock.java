package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.block.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Mayın. Koyan ve takımı dışında basan her canlıda patlar; koyan eğilip sağ tıkla geri alır, başkası kırmaya kalkarsa elinde patlar. */
public final class LandmineBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(3.4, 0, 3.4, 12.6, 2.8, 12.6);

    public LandmineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return canSurvive(defaultBlockState(), context.getLevel(), context.getClickedPos()) ? defaultBlockState() : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportRigidBlock(level, pos.below());
    }

    /** Altındaki blok gidince mayın da gider, patlamaz. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos next, BlockState neighbour, net.minecraft.util.RandomSource random) {
        return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, side, next, neighbour, random);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LandmineEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlocks.LANDMINE_ENTITY.get(), LandmineEntity::tick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof LandmineEntity mine) {
            mine.own(player);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer user && level.getBlockEntity(pos) instanceof LandmineEntity mine) {
            if (!mine.ownedBy(user) || !user.mayBuild()) {
                return InteractionResult.PASS;
            }
            if (!user.isShiftKeyDown()) {
                user.sendOverlayMessage(Component.translatable("barrelworks.mine.pick_up").withStyle(ChatFormatting.GRAY));
                return InteractionResult.SUCCESS;
            }
            level.removeBlock(pos, false);
            if (!user.getAbilities().instabuild) {
                com.cayadev.barrelworks.bench.Workbench.give(user, new ItemStack(this));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Başkasının mayınını söken onu patlatır. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel world && player instanceof ServerPlayer user && !user.isCreative() && world.getBlockEntity(pos) instanceof LandmineEntity mine && !mine.ownedBy(user)) {
            mine.burst(world);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Yanındaki patlama mayını da patlatır. */
    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, java.util.function.BiConsumer<ItemStack, BlockPos> drops) {
        if (level.getBlockEntity(pos) instanceof LandmineEntity mine) {
            mine.soon();
        }
    }
}
