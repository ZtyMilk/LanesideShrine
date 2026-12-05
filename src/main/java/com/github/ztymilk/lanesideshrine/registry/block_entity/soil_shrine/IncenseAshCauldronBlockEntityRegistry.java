package com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine;

import com.github.ztymilk.lanesideshrine.block.entity.IncenseAshCauldronBlockEntity;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.IncenseAshCauldronRegistry;

import net.minecraft.world.level.block.entity.BlockEntityType;

// 香灰炼药锅(incense ash cauldron)类block entity注册
public final class IncenseAshCauldronBlockEntityRegistry {
    public static final BlockEntityType<IncenseAshCauldronBlockEntity> INCENSE_ASH_CAULDRON =
            ModRegistry.registerBlockEntity(
                    "incense_ash_cauldron",
                    IncenseAshCauldronBlockEntity::new,
                    IncenseAshCauldronRegistry.INCENSE_ASH_CAULDRON);

    public static void initialize() {
    }
}
