package ru.whatmod.event;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.whatmod.WhatMod;
import ru.whatmod.anomaly.ActiveAnomaly;
import ru.whatmod.anomaly.AnomalyManager;
import ru.whatmod.anomaly.AnomalyType;
import ru.whatmod.entity.GiantChicken;
import ru.whatmod.registry.ModEntities;

import java.util.Random;

/**
 * Every few minutes, chance to start a random anomaly near a player in Overworld.
 */
public class AnomalyScheduler {
    private static final Random RANDOM = new Random();
    /** Check every 90 seconds */
    private static final int CHECK_INTERVAL = 20 * 90;
    private int counter = 0;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!WhatMod.enabled) {
            return;
        }
        counter++;
        if (counter < CHECK_INTERVAL) {
            // still tick active anomalies each server tick via level tick
            return;
        }
        counter = 0;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.dimension() != Level.OVERWORLD) {
                continue;
            }
            if (level.players().isEmpty()) {
                continue;
            }
            // max concurrent anomalies
            long countHere = AnomalyManager.all().stream()
                    .filter(a -> a.dimension.equals(level.dimension()))
                    .count();
            if (countHere >= 3) {
                continue;
            }
            if (RANDOM.nextFloat() > 0.55F) {
                continue; // 45% chance each check
            }
            ServerPlayer victim = level.players().get(RANDOM.nextInt(level.players().size()));
            startRandom(level, victim.blockPosition());
        }
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        AnomalyManager.tick(level);
    }

    public static void startRandom(ServerLevel level, BlockPos near) {
        AnomalyType[] types = AnomalyType.values();
        AnomalyType type = types[RANDOM.nextInt(types.length)];
        start(level, near, type);
    }

    public static void start(ServerLevel level, BlockPos near, AnomalyType type) {
        int ox = near.getX() + RANDOM.nextInt(33) - 16;
        int oz = near.getZ() + RANDOM.nextInt(33) - 16;
        int oy = near.getY();
        BlockPos center = new BlockPos(ox, oy, oz);
        int radius = switch (type) {
            case SLIME_RAIN, CHICKEN_RAIN, BLOOD_SKY -> 48;
            case QUIET_ZONE, STICKY_ZONE -> 16;
            case GIANT_CHICKEN -> 24;
        };

        ActiveAnomaly anomaly = new ActiveAnomaly(
                type, center, radius, level.dimension(), type.defaultDurationTicks());
        AnomalyManager.add(anomaly);

        for (ServerPlayer p : level.players()) {
            if (p.blockPosition().closerThan(center, radius + 32)) {
                p.displayClientMessage(
                        Component.translatable("message.whatmod.anomaly_start", type.displayName()),
                        false);
            }
        }

        if (type == AnomalyType.GIANT_CHICKEN) {
            GiantChicken chicken = ModEntities.GIANT_CHICKEN.get().create(level);
            if (chicken != null) {
                chicken.moveTo(center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5,
                        RANDOM.nextFloat() * 360F, 0);
                level.addFreshEntity(chicken);
            }
    }
}

/** Attributes must be registered on MOD bus */
@Mod.EventBusSubscriber(modid = WhatMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
class AttributeEvents {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GIANT_CHICKEN.get(), GiantChicken.createAttributes().build());
    }
}
