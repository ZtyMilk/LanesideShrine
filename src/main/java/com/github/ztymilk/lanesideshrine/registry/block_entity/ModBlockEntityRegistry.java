package com.github.ztymilk.lanesideshrine.registry.block_entity;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.IncenseAshCauldronBlockEntityRegistry;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.IncenseStickBlockEntityRegistry;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.SoilDeityStatueBlockEntityRegistry;

// block entity注册总入口
public final class ModBlockEntityRegistry {
    public static void initialize() {
        SoilDeityStatueBlockEntityRegistry.initialize();
        IncenseStickBlockEntityRegistry.initialize();
        IncenseAshCauldronBlockEntityRegistry.initialize();
        LanesideShrine.LOGGER.info(
                "Registered block entities for {}",
                LanesideShrine.MOD_ID);
    }
}
