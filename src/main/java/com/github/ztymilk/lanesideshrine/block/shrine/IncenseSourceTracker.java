package com.github.ztymilk.lanesideshrine.block.shrine;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 维护各维度当前活跃焚香源（线香、香灰炼药锅及后续扩展香种）及其对应驱散半径。
 * 每个焚香源独立记录生效半径，便于后续如金香等高阶香种拥有不同驱怪范围。
 */
public final class IncenseSourceTracker {
    public static final int DEFAULT_REPEL_RADIUS = 8;

    private static final Map<ResourceKey<Level>, Map<BlockPos, Integer>> SOURCES_BY_DIMENSION =
            new ConcurrentHashMap<>();

    private IncenseSourceTracker() {
    }

    public static void initialize() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SOURCES_BY_DIMENSION.clear());
    }

    /**
     * 更新指定坐标处的焚香驱散半径；radius <= 0 表示该香源不再激活并移除追踪。
     */
    public static void setActive(Level level, BlockPos pos, int radius) {
        if (level == null || level.isClientSide()) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        if (radius > 0) {
            SOURCES_BY_DIMENSION
                    .computeIfAbsent(dimension, ignored -> new ConcurrentHashMap<>())
                    .put(pos.immutable(), radius);
        } else {
            Map<BlockPos, Integer> sources = SOURCES_BY_DIMENSION.get(dimension);
            if (sources != null) {
                sources.remove(pos);
            }
        }
    }

    /**
     * 查找当前覆盖指定实体坐标的最近活跃焚香源；extraMargin 用于逃离 AI 的滞回退出缓冲半径。
     */
    public static BlockPos findRepellingSource(Level level, BlockPos entityPos, int extraMargin) {
        if (level == null || level.isClientSide()) {
            return null;
        }
        Map<BlockPos, Integer> sources = SOURCES_BY_DIMENSION.get(level.dimension());
        if (sources == null || sources.isEmpty()) {
            return null;
        }
        double bestDistSq = Double.MAX_VALUE;
        BlockPos best = null;
        for (Map.Entry<BlockPos, Integer> entry : sources.entrySet()) {
            int effectiveRadius = entry.getValue() + Math.max(0, extraMargin);
            double maxDistSq = (double) effectiveRadius * effectiveRadius;
            double distSq = entry.getKey().distSqr(entityPos);
            if (distSq <= maxDistSq && distSq < bestDistSq) {
                bestDistSq = distSq;
                best = entry.getKey();
            }
        }
        return best;
    }
}
