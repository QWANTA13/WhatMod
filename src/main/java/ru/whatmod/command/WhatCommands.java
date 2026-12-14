package ru.whatmod.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.whatmod.WhatMod;
import ru.whatmod.anomaly.AnomalyManager;
import ru.whatmod.anomaly.AnomalyType;
import ru.whatmod.anomaly.ActiveAnomaly;
import ru.whatmod.event.AnomalyScheduler;

public class WhatCommands {

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("what")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("on")
                                .executes(ctx -> {
                                    WhatMod.enabled = true;
                                    ctx.getSource().sendSuccess(() -> Component.literal("WHAT?! ON"), true);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("off")
                                .executes(ctx -> {
                                    WhatMod.enabled = false;
                                    AnomalyManager.clear();
                                    ctx.getSource().sendSuccess(() -> Component.literal("WHAT?! OFF"), true);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("status")
                                .executes(ctx -> {
                                    if (ctx.getSource().getEntity() instanceof ServerPlayer p
                                            && p.level() instanceof ServerLevel level) {
                                        ActiveAnomaly n = AnomalyManager.nearest(level, p.blockPosition());
                                        if (n == null) {
                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal("Рядом аномалий нет"), false);
                                        } else {
                                            int d = (int) Math.sqrt(n.center.distToCenterSqr(p.blockPosition()));
                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            n.type.displayName() + " ~" + d + "м, ещё "
                                                                    + (n.ticksLeft / 20) + "с"),
                                                    false);
                                        }
                                    }
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("start")
                                .then(Commands.argument("type", StringArgumentType.string())
                                        .executes(ctx -> {
                                            if (!(ctx.getSource().getEntity() instanceof ServerPlayer p)) {
                                                return 0;
                                            }
                                            if (!(p.level() instanceof ServerLevel level)) {
                                                return 0;
                                            }
                                            String name = StringArgumentType.getString(ctx, "type");
                                            AnomalyType type;
                                            try {
                                                type = AnomalyType.valueOf(name.toUpperCase());
                                            } catch (Exception e) {
                                                ctx.getSource().sendFailure(
                                                        Component.literal("Типы: SLIME_RAIN CHICKEN_RAIN QUIET_ZONE STICKY_ZONE GIANT_CHICKEN BLOOD_SKY"));
                                                return 0;
                                            }
                                            AnomalyScheduler.start(level, p.blockPosition(), type);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("random")
                                .executes(ctx -> {
                                    if (ctx.getSource().getEntity() instanceof ServerPlayer p
                                            && p.level() instanceof ServerLevel level) {
                                        AnomalyScheduler.startRandom(level, p.blockPosition());
                                    }
                                    return Command.SINGLE_SUCCESS;
                                }))
        );
    }
}
