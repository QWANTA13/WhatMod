package ru.whatmod.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.whatmod.WhatMod;
import ru.whatmod.entity.GiantChicken;

public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WhatMod.MOD_ID);

    public static final RegistryObject<EntityType<GiantChicken>> GIANT_CHICKEN =
            ENTITIES.register("giant_chicken",
                    () -> EntityType.Builder.<GiantChicken>of(GiantChicken::new, MobCategory.MONSTER)
                            .sized(1.8F, 2.4F)
                            .clientTrackingRange(10)
                            .build("giant_chicken"));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }
}
