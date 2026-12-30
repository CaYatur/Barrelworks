package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.block.ModBlocks;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Uzaktan patlayıcı: her yüzeye yapışır, koyanın kumandasıyla patlar. Koyan sağ tıkla geri alır. */
public final class RemoteChargeBlock extends FaceAttachedHorizontalDirectionalBlock implements EntityBlock {
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Map.of(
            Direction.UP, Block.box(3.4, 0, 3.4, 12.6, 4.8, 12.6), Direction.DOWN, Block.box(3.4, 11.2, 3.4, 12.6, 16, 12.6),
            Direction.NORTH, Block.box(3.4, 3.4, 11.2, 12.6, 12.6, 16), Direction.SOUTH, Block.box(3.4, 3.4, 0, 12.6, 12.6, 4.8),
            Direction.WEST, Block.box(11.2, 3.4, 3.4, 16, 12.6, 12.6), Direction.EAST, Block.box(0, 3.4, 3.4, 4.8, 12.6, 12.6)));

    public RemoteChargeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(getConnectedDirection(state));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RemoteChargeEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || type != ModBlocks.REMOTE_CHARGE_ENTITY.get() ? null : (BlockEntityTicker<T>) (BlockEntityTicker<RemoteChargeEntity>) RemoteChargeEntity::tick;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof RemoteChargeEntity charge) {
            charge.own(player);
            player.sendOverlayMessage(Component.translatable("barrelworks.charge.planted", RemoteChargeEntity.near(player).size()).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer user && level.getBlockEntity(pos) instanceof RemoteChargeEntity charge) {
            if (!charge.ownedBy(user) || !user.mayBuild()) {
                return InteractionResult.PASS;
            }
            level.removeBlock(pos, false);
            if (!user.getAbilities().instabuild) {
                com.cayadev.barrelworks.bench.Workbench.give(user, new ItemStack(this));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> drops) {
        if (level.getBlockEntity(pos) instanceof RemoteChargeEntity charge) {
            charge.soon();
        }
    }
}
