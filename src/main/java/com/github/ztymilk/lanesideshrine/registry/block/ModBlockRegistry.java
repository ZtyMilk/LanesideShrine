package com.github.ztymilk.lanesideshrine.registry.block;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.IncenseAshCauldronRegistry;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.IncenseStickRegistry;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.SoilDeityStatueRegistry;

// block注册总入口
public final class ModBlockRegistry {
    public static void initialize() {
        SoilDeityStatueRegistry.initialize();
        IncenseStickRegistry.initialize();
        IncenseAshCauldronRegistry.initialize();
        LanesideShrine.LOGGER.info(
                "Registered blocks for {}",
                LanesideShrine.MOD_ID);
    }
}
