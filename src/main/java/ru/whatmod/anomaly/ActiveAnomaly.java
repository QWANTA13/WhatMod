package ru.whatmod.anomaly;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class ActiveAnomaly {
    public final AnomalyType type;
    public final BlockPos center;
    public final int radius;
    public final ResourceKey<Level> dimension;
    public int ticksLeft;

    public ActiveAnomaly(AnomalyType type, BlockPos center, int radius,
                         ResourceKey<Level> dimension, int ticksLeft) {
        this.type = type;
        this.center = center.immutable();
        this.radius = radius;
        this.dimension = dimension;
        this.ticksLeft = ticksLeft;
    }

    public boolean contains(BlockPos pos) {
        return pos.closerThan(center, radius);
    }
}
