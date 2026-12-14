package ru.whatmod.event;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.whatmod.WhatMod;
import ru.whatmod.entity.GiantChicken;
import ru.whatmod.registry.ModEntities;

@Mod.EventBusSubscriber(modid = WhatMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AttributeEvents {
    private AttributeEvents() {}

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GIANT_CHICKEN.get(),
                GiantChicken.createAttributes().build());
    }
}
