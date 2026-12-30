package com.cayadev.barrelworks.entity;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.gun.BombEntity;
import com.cayadev.barrelworks.gun.RangeTargetEntity;
import com.cayadev.barrelworks.gun.RocketEntity;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities TYPES = DeferredRegister.createEntities(Barrelworks.ID);

    public static final DeferredHolder<EntityType<?>, EntityType<RocketEntity>> RK7_ROCKET = TYPES.registerEntityType("rk7_rocket", RocketEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.35F, 0.35F).clientTrackingRange(96).updateInterval(1));

    /** BL-40'ın attığı bomba. */
    public static final DeferredHolder<EntityType<?>, EntityType<RocketEntity>> BL40_GRENADE = TYPES.registerEntityType("bl40_grenade", RocketEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.25F, 0.25F).clientTrackingRange(96).updateInterval(1));

    /** Oyuncuyla aynı boyda. */
    public static final DeferredHolder<EntityType<?>, EntityType<TargetDummyEntity>> TARGET_DUMMY = TYPES.registerEntityType("target_dummy", TargetDummyEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(96).updateInterval(4));

    /** Atış poligonunun gelip giden hedefi. */
    public static final DeferredHolder<EntityType<?>, EntityType<RangeTargetEntity>> RANGE_TARGET = TYPES.registerEntityType("range_target", RangeTargetEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(96).updateInterval(1).noSave().noSummon());

    /** Atılan bomba ve yanan molotof. */
    public static final DeferredHolder<EntityType<?>, EntityType<BombEntity>> BOMB = TYPES.registerEntityType("bomb", BombEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.25F, 0.25F).clientTrackingRange(96).updateInterval(1));

    private ModEntities() {
    }

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(TARGET_DUMMY.get(), ArmorStand.createAttributes().build());
        event.put(RANGE_TARGET.get(), ArmorStand.createAttributes().build());
    }
}
