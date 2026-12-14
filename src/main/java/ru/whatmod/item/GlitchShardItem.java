package ru.whatmod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class GlitchShardItem extends Item {
    public GlitchShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx,
                                List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.whatmod.glitch_shard"));
    }
}
