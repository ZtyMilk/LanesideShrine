package com.github.ztymilk.lanesideshrine.block.shrine;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 维护各维度当前已加载且处于激活态的土地公像坐标集合。
 * 供熔炉等外部逻辑 O(已激活土地公数量) 快速查询，无需遍历区块与箱子等其他方块实体。
 */
public final class SoilDeityStatueTracker {
    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVATED_BY_DIMENSION = new ConcurrentHashMap<>();

    private SoilDeityStatueTracker() {
    }

    public static void initialize() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVATED_BY_DIMENSION.clear());
    }

    public static void setActivated(Level level, BlockPos pos, boolean activated) {
        if (level == null || level.isClientSide()) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        if (activated) {
            ACTIVATED_BY_DIMENSION
                    .computeIfAbsent(dimension, ignored -> ConcurrentHashMap.newKeySet())
                    .add(pos.immutable());
        } else {
            Set<BlockPos> statues = ACTIVATED_BY_DIMENSION.get(dimension);
            if (statues != null) {
                statues.remove(pos);
            }
        }
    }

    public static boolean hasActivatedStatueNearby(Level level, BlockPos center, int horizontalRadius) {
        Set<BlockPos> statues = ACTIVATED_BY_DIMENSION.get(level.dimension());
        if (statues == null || statues.isEmpty()) {
            return false;
        }
        int maxRadiusSq = horizontalRadius * horizontalRadius;
        for (BlockPos statuePos : statues) {
            int dx = statuePos.getX() - center.getX();
            int dz = statuePos.getZ() - center.getZ();
            if (dx * dx + dz * dz <= maxRadiusSq) {
                return true;
            }
        }
        return false;
    }
}
