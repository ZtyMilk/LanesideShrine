package com.github.ztymilk.lanesideshrine.registry.item;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.registry.item.soil_shrine.IncenseAshBucketItemRegistry;
import com.github.ztymilk.lanesideshrine.registry.item.soil_shrine.IncenseAshItemRegistry;
import com.github.ztymilk.lanesideshrine.registry.item.soil_shrine.PollenItemRegistry;
import com.github.ztymilk.lanesideshrine.registry.item.soil_shrine.WoodPowderItemRegistry;

// item注册总入口
public final class ModItemRegistry {
    public static void initialize() {
        IncenseAshItemRegistry.initialize();
        IncenseAshBucketItemRegistry.initialize();
        WoodPowderItemRegistry.initialize();
        PollenItemRegistry.initialize();
        LanesideShrine.LOGGER.info(
                "Registered items for {}",
                LanesideShrine.MOD_ID);
    }
}
