package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.item.ModSounds;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Silahçı köylü: iş yeri silah tezgâhıdır. Takasları veri dosyalarındadır (tools/tarifler.py). */
public final class Gunsmith {
    public static final DeferredRegister<PoiType> PLACES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, Barrelworks.ID);
    public static final DeferredRegister<VillagerProfession> JOBS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, Barrelworks.ID);
    private static final ResourceKey<PoiType> PLACE = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Barrelworks.id("gunsmith"));

    static {
        PLACES.register("gunsmith", () -> new PoiType(ImmutableSet.copyOf(ModBlocks.GUN_BENCH.get().getStateDefinition().getPossibleStates()), 1, 1));
    }

    public static final Supplier<VillagerProfession> JOB = JOBS.register("gunsmith", () -> {
        Predicate<Holder<PoiType>> bench = place -> place.is(PLACE);
        return new VillagerProfession(Component.translatable("entity.barrelworks.villager.gunsmith"), bench, bench, ImmutableSet.of(), ImmutableSet.of(), ModSounds.ATTACH_SNAP.get(), trades());
    });

    private Gunsmith() {
    }

    private static Int2ObjectMap<ResourceKey<TradeSet>> trades() {
        Int2ObjectMap<ResourceKey<TradeSet>> levels = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            levels.put(level, ResourceKey.create(Registries.TRADE_SET, Barrelworks.id("gunsmith/level_" + level)));
        }
        return levels;
    }
}
