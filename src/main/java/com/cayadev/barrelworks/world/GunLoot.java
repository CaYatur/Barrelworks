package com.cayadev.barrelworks.world;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Sandık ganimetine bir tablo daha ekler. Sunucu ayarından kapatılabildiği için oyunun kendi ekleyicisi yetmez. */
public final class GunLoot extends LootModifier {
    public static final MapCodec<GunLoot> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(loot -> loot.table)).apply(instance, GunLoot::new));
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Barrelworks.ID);
    private static final Supplier<MapCodec<GunLoot>> TYPE = TYPES.register("gun_loot", () -> CODEC);

    private final ResourceKey<LootTable> table;

    private GunLoot(Optional<Holder<LootItemCondition>> condition, int priority, ResourceKey<LootTable> table) {
        super(condition, priority);
        this.table = table;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (BarrelworksConfig.LOOT.get()) {
            context.getResolver().lookupOrThrow(Registries.LOOT_TABLE).get(table).ifPresent(extra ->
                    extra.value().getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), loot::add)));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return TYPE.get();
    }
}
