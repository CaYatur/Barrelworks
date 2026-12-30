package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.gun.GunItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Silah rafı: duvara asılır, üç silah taşır ve gösterir. Bakılan sıraya koyar, boş elle oradan alır. */
public final class GunRackBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Map.of(
            Direction.NORTH, Block.box(0, 0, 11.4, 16, 16, 16), Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 4.6),
            Direction.WEST, Block.box(11.4, 0, 0, 16, 16, 16), Direction.EAST, Block.box(0, 0, 0, 4.6, 16, 16)));

    public GunRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GunRackEntity(pos, state);
    }

    /** Bakılan sıra: 0 altta, 2 üstte. */
    private static int row(BlockPos pos, BlockHitResult hit) {
        return Math.clamp((int) Math.floor((hit.getLocation().y - pos.getY()) * GunRackEntity.SIZE), 0, GunRackEntity.SIZE - 1);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // Geri alamayacak olan bırakamaz da.
        if (GunItem.of(stack) == null || !player.mayBuild()) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GunRackEntity rack) {
            int row = rack.freeFrom(row(pos, hit));
            if (row >= 0) {
                rack.put(row, player.getAbilities().instabuild ? stack.copy() : stack.split(1));
                level.playSound(null, pos, com.cayadev.barrelworks.item.ModSounds.ATTACH_SNAP.get(), SoundSource.BLOCKS, 0.7F, 0.8F);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GunRackEntity rack) {
            ItemStack gun = rack.take(row(pos, hit));
            if (!gun.isEmpty()) {
                player.setItemInHand(InteractionHand.MAIN_HAND, gun);
                level.playSound(null, pos, com.cayadev.barrelworks.item.ModSounds.DRAW.get(), SoundSource.BLOCKS, 0.7F, 1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
