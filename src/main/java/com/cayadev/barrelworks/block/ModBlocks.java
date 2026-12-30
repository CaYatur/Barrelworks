package com.cayadev.barrelworks.block;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.compat.Props;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.world.RangeBoardBlock;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import com.cayadev.barrelworks.world.TurretBlock;
import com.cayadev.barrelworks.world.AmmoCrateBlock;
import com.cayadev.barrelworks.world.AmmoCrateEntity;
import com.cayadev.barrelworks.world.GunRackBlock;
import com.cayadev.barrelworks.world.GunRackEntity;
import com.cayadev.barrelworks.world.LandmineBlock;
import com.cayadev.barrelworks.world.LandmineEntity;
import com.cayadev.barrelworks.world.RemoteChargeBlock;
import com.cayadev.barrelworks.world.RemoteChargeEntity;
import com.cayadev.barrelworks.world.TurretEntity;
import java.util.List;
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

    /** Oyunun taşından sağlam, patlamaya obsidyen kadar değilse de dayanır. */
    public static final DeferredBlock<SandbagBlock> SANDBAG = BLOCKS.registerBlock("sandbag", SandbagBlock::new,
            properties -> Props.sand(properties).strength(2, 30).noOcclusion());
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE = BLOCKS.registerBlock("barbed_wire", BarbedWireBlock::new,
            properties -> Props.wire(properties).strength(3, 4).noCollision().noOcclusion());
    public static final DeferredBlock<LandmineBlock> LANDMINE = BLOCKS.registerBlock("landmine", LandmineBlock::new,
            properties -> Props.metal(properties).strength(1, 0).noCollision().noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LandmineEntity>> LANDMINE_ENTITY = ENTITIES.register("landmine",
            () -> new BlockEntityType<>(LandmineEntity::new, LANDMINE.get()));
    public static final DeferredBlock<RemoteChargeBlock> REMOTE_CHARGE = BLOCKS.registerBlock("remote_charge", RemoteChargeBlock::new,
            properties -> Props.metal(properties).strength(0.8F, 0).noCollision().noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RemoteChargeEntity>> REMOTE_CHARGE_ENTITY = ENTITIES.register("remote_charge",
            () -> new BlockEntityType<>(RemoteChargeEntity::new, REMOTE_CHARGE.get()));
    public static final DeferredBlock<GunRackBlock> GUN_RACK = BLOCKS.registerBlock("gun_rack", GunRackBlock::new,
            properties -> Props.wood(properties).strength(2, 3).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GunRackEntity>> GUN_RACK_ENTITY = ENTITIES.register("gun_rack",
            () -> new BlockEntityType<>(GunRackEntity::new, GUN_RACK.get()));
    public static final DeferredBlock<AmmoCrateBlock> AMMO_CRATE = BLOCKS.registerBlock("ammo_crate", AmmoCrateBlock::new,
            properties -> Props.wood(properties).strength(2.5F, 6).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmmoCrateEntity>> AMMO_CRATE_ENTITY = ENTITIES.register("ammo_crate",
            () -> new BlockEntityType<>(AmmoCrateEntity::new, AMMO_CRATE.get()));

    static {
        for (DeferredBlock<?> block : List.of(SANDBAG, BARBED_WIRE, LANDMINE, REMOTE_CHARGE, GUN_RACK, AMMO_CRATE)) {
            ModItems.ITEMS.registerSimpleBlockItem(block);
        }
        ModItems.ITEMS.registerSimpleBlockItem(TURRET);
        ModItems.ITEMS.registerSimpleBlockItem(GUN_BENCH);
        ModItems.ITEMS.registerSimpleBlockItem(RANGE_BOARD);
    }

    private ModBlocks() {
    }
}
