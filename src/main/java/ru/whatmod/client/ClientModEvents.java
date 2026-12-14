package ru.whatmod.client;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.whatmod.WhatMod;
import ru.whatmod.entity.GiantChicken;
import ru.whatmod.registry.ModEntities;

@Mod.EventBusSubscriber(modid = WhatMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private static final ResourceLocation CHICK_TEX =
            ResourceLocation.withDefaultNamespace("textures/entity/chicken.png");

    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GIANT_CHICKEN.get(), ctx ->
                new MobRenderer<GiantChicken, ChickenModel<GiantChicken>>(
                        ctx,
                        new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)),
                        0.8F) {
                    @Override
                    public ResourceLocation getTextureLocation(GiantChicken entity) {
                        return CHICK_TEX;
                    }

                    @Override
                    protected float getFlipDegrees(GiantChicken entity) {
                        return 180.0F;
                    }
                });
    }
}
