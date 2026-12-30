package com.cayadev.barrelworks;

import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.effect.ModEffects;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.gun.ArmedPillagers;
import com.cayadev.barrelworks.gun.Guns;
import com.cayadev.barrelworks.gun.Smoke;
import com.cayadev.barrelworks.item.Gear;
import com.cayadev.barrelworks.item.ModComponents;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.ModParticles;
import com.cayadev.barrelworks.item.ModSounds;
import com.cayadev.barrelworks.item.ModTabs;
import com.cayadev.barrelworks.net.ModPayloads;
import com.cayadev.barrelworks.world.GunLoot;
import com.cayadev.barrelworks.world.Gunsmith;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(Barrelworks.ID)
public final class Barrelworks {
    public static final String ID = "barrelworks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Barrelworks(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModBlocks.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModComponents.TYPES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModParticles.TYPES.register(modBus);
        ModTabs.TABS.register(modBus);
        ModEntities.TYPES.register(modBus);
        GunLoot.TYPES.register(modBus);
        Gunsmith.PLACES.register(modBus);
        Gunsmith.JOBS.register(modBus);
        modBus.addListener(ModEntities::attributes);
        modBus.addListener(ModPayloads::register);
        container.registerConfig(ModConfig.Type.SYNCED, BarrelworksConfig.SERVER);
        container.registerConfig(ModConfig.Type.CLIENT, BarrelworksConfig.CLIENT);
        NeoForge.EVENT_BUS.register(Guns.class);
        NeoForge.EVENT_BUS.register(ArmedPillagers.class);
        NeoForge.EVENT_BUS.register(Smoke.class);
        NeoForge.EVENT_BUS.register(Gear.class);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
