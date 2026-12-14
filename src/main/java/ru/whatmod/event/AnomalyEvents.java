package ru.whatmod.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.whatmod.WhatMod;
import ru.whatmod.anomaly.AnomalyManager;
import ru.whatmod.anomaly.AnomalyType;

public class AnomalyEvents {

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!WhatMod.enabled) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (level.getGameTime() % 20 != 0) {
            return;
        }

        if (AnomalyManager.inType(level, entity.blockPosition(), AnomalyType.STICKY_ZONE)) {
            entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN, 40, 1, true, false, true));
        }

        if (entity instanceof ServerPlayer player
                && AnomalyManager.inType(level, player.blockPosition(), AnomalyType.BLOOD_SKY)) {
            if (level.getGameTime() % 100 == 0) {
                player.causeFoodExhaustion(0.4F);
            }
        }
    }

    @SubscribeEvent
    public void onCreeperDeath(LivingDeathEvent event) {
        if (!WhatMod.enabled) {
            return;
        }
        if (!(event.getEntity() instanceof Creeper creeper)) {
            return;
        }
        if (!(creeper.level() instanceof ServerLevel level)) {
            return;
        }
        if (AnomalyManager.nearest(level, creeper.blockPosition()) != null
                && level.random.nextFloat() < 0.25F) {
            double x = creeper.getX();
            double y = creeper.getY();
            double z = creeper.getZ();
            level.getServer().tell(new net.minecraft.server.TickTask(
                    level.getServer().getTickCount() + 40,
                    () -> {
                        level.explode(null, x, y, z, 1.5F, false,
                                Level.ExplosionInteraction.MOB);
                        AnomalyManager.tryDropShard(level,
                                net.minecraft.core.BlockPos.containing(x, y, z), 0.15F);
                    }));
        }
    }
}
