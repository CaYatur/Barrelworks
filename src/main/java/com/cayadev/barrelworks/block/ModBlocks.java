package com.cayadev.barrelworks.block;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.compat.Props;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.world.RangeBoardBlock;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import com.cayadev.barrelworks.world.TurretBlock;
import com.cayadev.barrelworks.world.TurretEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Bloklar. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Barrelworks.ID);
    public static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Barrelworks.ID);

    public static final DeferredBlock<GunBenchBlock> GUN_BENCH = BLOCKS.registerBlock("gun_bench", GunBenchBlock::new,
            properties -> Props.metal(properties).strength(3.5F, 6).noOcclusion());

    public static final DeferredBlock<RangeBoardBlock> RANGE_BOARD = BLOCKS.registerBlock("range_board", RangeBoardBlock::new,
            properties -> Props.wood(properties).strength(2, 3).noOcclusion());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RangeBoardEntity>> RANGE_BOARD_ENTITY = ENTITIES.register("range_board",
            () -> new BlockEntityType<>(RangeBoardEntity::new, RANGE_BOARD.get()));

    public static final DeferredBlock<TurretBlock> TURRET = BLOCKS.registerBlock("sentry_turret", TurretBlock::new,
            properties -> Props.metal(properties).strength(4, 12).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurretEntity>> TURRET_ENTITY = ENTITIES.register("sentry_turret",
            () -> new BlockEntityType<>(TurretEntity::new, TURRET.get()));

    static {
        ModItems.ITEMS.registerSimpleBlockItem(TURRET);
        ModItems.ITEMS.registerSimpleBlockItem(GUN_BENCH);
        ModItems.ITEMS.registerSimpleBlockItem(RANGE_BOARD);
    }

    private ModBlocks() {
    }
}
