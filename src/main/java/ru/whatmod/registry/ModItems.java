package ru.whatmod.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.whatmod.WhatMod;
import ru.whatmod.item.GlitchShardItem;
import ru.whatmod.item.GlitchCompassItem;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WhatMod.MOD_ID);

    public static final RegistryObject<Item> GLITCH_SHARD = ITEMS.register("glitch_shard",
            () -> new GlitchShardItem(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> GLITCH_COMPASS = ITEMS.register("glitch_compass",
            () -> new GlitchCompassItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
