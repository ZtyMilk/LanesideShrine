package com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine;

import com.github.ztymilk.lanesideshrine.block.entity.SoilDeityStatueBlockEntity;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.SoilDeityStatueRegistry;

import net.minecraft.world.level.block.entity.BlockEntityType;

// 土地神像(soil deity statue)类block entity注册
public final class SoilDeityStatueBlockEntityRegistry {
    public static final BlockEntityType<SoilDeityStatueBlockEntity> SOIL_DEITY_STATUE = ModRegistry.registerBlockEntity(
            "soil_deity_statue",
            SoilDeityStatueBlockEntity::new,
            SoilDeityStatueRegistry.SOIL_DEITY_STATUE);

    public static void initialize() {
    }
}
