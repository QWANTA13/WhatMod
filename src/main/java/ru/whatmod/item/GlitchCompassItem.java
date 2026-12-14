package ru.whatmod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ru.whatmod.anomaly.AnomalyManager;
import ru.whatmod.anomaly.ActiveAnomaly;

import java.util.List;

public class GlitchCompassItem extends Item {
    public GlitchCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ActiveAnomaly nearest = AnomalyManager.nearest(serverPlayer.serverLevel(), serverPlayer.blockPosition());
            if (nearest == null) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.whatmod.compass_none"), true);
            } else {
                int dist = (int) Math.sqrt(nearest.center.distToCenterSqr(serverPlayer.blockPosition()));
                serverPlayer.displayClientMessage(
                        Component.translatable("message.whatmod.compass_found",
                                nearest.type.displayName(), dist), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx,
                                List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.whatmod.glitch_compass"));
    }
}
