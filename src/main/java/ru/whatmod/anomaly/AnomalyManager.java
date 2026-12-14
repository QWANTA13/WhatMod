package ru.whatmod.anomaly;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import ru.whatmod.registry.ModItems;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class AnomalyManager {
    private static final List<ActiveAnomaly> ACTIVE = new ArrayList<>();
    private static final Random RANDOM = new Random();

    private AnomalyManager() {}

    public static List<ActiveAnomaly> all() {
        return ACTIVE;
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void add(ActiveAnomaly a) {
        ACTIVE.add(a);
    }

    public static ActiveAnomaly nearest(ServerLevel level, BlockPos pos) {
        ActiveAnomaly best = null;
        double bestDist = Double.MAX_VALUE;
        for (ActiveAnomaly a : ACTIVE) {
            if (!a.dimension.equals(level.dimension())) {
                continue;
            }
            double d = a.center.distToCenterSqr(pos);
            if (d < bestDist) {
                bestDist = d;
                best = a;
            }
        }
        return best;
    }

    public static boolean inType(ServerLevel level, BlockPos pos, AnomalyType type) {
        for (ActiveAnomaly a : ACTIVE) {
            if (a.type == type && a.dimension.equals(level.dimension()) && a.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public static void tick(ServerLevel level) {
        Iterator<ActiveAnomaly> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveAnomaly a = it.next();
            if (!a.dimension.equals(level.dimension())) {
                continue;
            }
            a.ticksLeft--;
            if (a.ticksLeft <= 0) {
                it.remove();
                continue;
            }
            tickAnomaly(level, a);
        }
    }

    private static void tickAnomaly(ServerLevel level, ActiveAnomaly a) {
        switch (a.type) {
            case SLIME_RAIN -> tickSlimeRain(level, a);
            case CHICKEN_RAIN -> tickChickenRain(level, a);
            case STICKY_ZONE -> { /* effect applied in AnomalyEvents living tick */ }
            case QUIET_ZONE, BLOOD_SKY, GIANT_CHICKEN -> { }
        }
    }

    private static void tickSlimeRain(ServerLevel level, ActiveAnomaly a) {
        if (level.getGameTime() % 25 != 0) {
            return;
        }
        for (ServerPlayer p : level.players()) {
            if (!a.contains(p.blockPosition())) {
                continue;
            }
            if (RANDOM.nextFloat() > 0.45F) {
                continue;
            }
            double x = p.getX() + (RANDOM.nextDouble() - 0.5) * 12;
            double y = p.getY() + 10 + RANDOM.nextDouble() * 6;
            double z = p.getZ() + (RANDOM.nextDouble() - 0.5) * 12;
            var slime = net.minecraft.world.entity.EntityType.SLIME.create(level);
            if (slime != null) {
                slime.setSize(1, true);
                slime.moveTo(x, y, z, 0, 0);
                level.addFreshEntity(slime);
            }
        }
    }

    private static void tickChickenRain(ServerLevel level, ActiveAnomaly a) {
        if (level.getGameTime() % 20 != 0) {
            return;
        }
        for (ServerPlayer p : level.players()) {
            if (!a.contains(p.blockPosition())) {
                continue;
            }
            if (RANDOM.nextFloat() > 0.5F) {
                continue;
            }
            double x = p.getX() + (RANDOM.nextDouble() - 0.5) * 14;
            double y = p.getY() + 12 + RANDOM.nextDouble() * 5;
            double z = p.getZ() + (RANDOM.nextDouble() - 0.5) * 14;
            var chicken = net.minecraft.world.entity.EntityType.CHICKEN.create(level);
            if (chicken != null) {
                chicken.moveTo(x, y, z, RANDOM.nextFloat() * 360, 0);
                level.addFreshEntity(chicken);
            }
            if (RANDOM.nextFloat() < 0.35F) {
                level.addFreshEntity(new ItemEntity(level, x, y, z,
                        new ItemStack(net.minecraft.world.item.Items.EGG)));
            }
        }
    }

    public static void tryDropShard(ServerLevel level, BlockPos pos, float chance) {
        if (RANDOM.nextFloat() < chance) {
            level.addFreshEntity(new ItemEntity(level,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    new ItemStack(ModItems.GLITCH_SHARD.get())));
        }
    }
}
