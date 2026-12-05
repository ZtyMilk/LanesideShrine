package com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine;

import com.github.ztymilk.lanesideshrine.block.entity.IncenseStickBlockEntity;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.IncenseStickRegistry;

import net.minecraft.world.level.block.entity.BlockEntityType;

// 线香(incense stick)类block entity注册
public final class IncenseStickBlockEntityRegistry {
    public static final BlockEntityType<IncenseStickBlockEntity> INCENSE_STICK = ModRegistry.registerBlockEntity(
            "incense_stick",
            IncenseStickBlockEntity::new,
            IncenseStickRegistry.INCENSE_STICK);

    public static void initialize() {
    }
}
