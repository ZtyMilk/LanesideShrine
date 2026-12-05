package com.github.ztymilk.lanesideshrine.registry.block.soil_shrine;

import com.github.ztymilk.lanesideshrine.block.IncenseStickBlock;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

// 香(incense stick)类block注册
public final class IncenseStickRegistry {
    public static final Block INCENSE_STICK = ModRegistry.registerBlock(
            "incense_stick",
            IncenseStickBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(0.1F)
                    .sound(SoundType.WOOD)
                    .noCollision()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> IncenseStickBlock.isBurning(state) ? 3 : 0));

    public static void initialize() {
    }
}
