package com.cayadev.barrelworks.block;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.item.ModItems;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Bloklar. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Barrelworks.ID);

    public static final DeferredBlock<GunBenchBlock> GUN_BENCH = BLOCKS.registerBlock("gun_bench", GunBenchBlock::new,
            properties -> properties.strength(3.5F, 6).sound(SoundType.METAL).noOcclusion());

    static {
        ModItems.ITEMS.registerSimpleBlockItem(GUN_BENCH);
    }

    private ModBlocks() {
    }
}
