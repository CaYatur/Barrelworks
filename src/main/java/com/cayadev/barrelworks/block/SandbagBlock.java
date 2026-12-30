package com.cayadev.barrelworks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kum torbası siperi: mermiyi geçirmez, patlamaya dayanır. Yan yana ve üst üste konanlar örgü gibi dizilir. */
public final class SandbagBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** Sıranın kayması; komşu torbalar birbirine kenetli görünür. */
    public static final BooleanProperty ODD = BooleanProperty.create("odd");
    private static final VoxelShape ALONG_X = Block.box(0, 0, 2.7, 16, 16, 13.3);
    private static final VoxelShape ALONG_Z = Block.box(2.7, 0, 0, 13.3, 16, 16);

    public SandbagBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(ODD, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, ODD);
    }

    /** Torbalar oyuncunun önüne, bakışına dik uzanır. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis across = context.getHorizontalDirection().getClockWise().getAxis();
        BlockPos pos = context.getClickedPos();
        int along = across == Direction.Axis.X ? pos.getX() : pos.getZ();
        return defaultBlockState().setValue(AXIS, across).setValue(ODD, (along + pos.getY() & 1) == 1);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180 ? state : state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }
}
