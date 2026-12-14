package ru.whatmod;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.whatmod.event.AnomalyEvents;
import ru.whatmod.event.AnomalyScheduler;
import ru.whatmod.registry.ModCreativeTabs;
import ru.whatmod.registry.ModEntities;
import ru.whatmod.registry.ModItems;
import ru.whatmod.command.WhatCommands;

@Mod(WhatMod.MOD_ID)
public class WhatMod {
    public static final String MOD_ID = "whatmod";

    /** Global master switch */
    public static boolean enabled = true;

    public WhatMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);
        ModEntities.register(modBus);
        ModCreativeTabs.register(modBus);

        MinecraftForge.EVENT_BUS.register(new AnomalyScheduler());
        MinecraftForge.EVENT_BUS.register(new AnomalyEvents());
        MinecraftForge.EVENT_BUS.register(new WhatCommands());
    }
}
