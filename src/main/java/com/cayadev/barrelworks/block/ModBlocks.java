package com.cayadev.barrelworks.block;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.world.RangeBoardBlock;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Bloklar. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Barrelworks.ID);
    public static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Barrelworks.ID);

    public static final DeferredBlock<GunBenchBlock> GUN_BENCH = BLOCKS.registerBlock("gun_bench", GunBenchBlock::new,
            properties -> properties.strength(3.5F, 6).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<RangeBoardBlock> RANGE_BOARD = BLOCKS.registerBlock("range_board", RangeBoardBlock::new,
            properties -> properties.strength(2, 3).sound(SoundType.WOOD).noOcclusion());

    public static final Supplier<BlockEntityType<RangeBoardEntity>> RANGE_BOARD_ENTITY = ENTITIES.register("range_board",
            () -> new BlockEntityType<>(RangeBoardEntity::new, RANGE_BOARD.get()));

    static {
        ModItems.ITEMS.registerSimpleBlockItem(GUN_BENCH);
        ModItems.ITEMS.registerSimpleBlockItem(RANGE_BOARD);
    }

    private ModBlocks() {
    }
}
