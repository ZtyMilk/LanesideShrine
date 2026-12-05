package com.github.ztymilk.lanesideshrine.registry.block.soil_shrine;

import com.github.ztymilk.lanesideshrine.block.SoilDeityStatueBlock;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

// 土地神像(soil deity statue)类block注册
public final class SoilDeityStatueRegistry {
    public static final Block SOIL_DEITY_STATUE = ModRegistry.registerBlock(
            "soil_deity_statue",
            SoilDeityStatueBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    public static void initialize() {
    }
}
