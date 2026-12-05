package com.github.ztymilk.lanesideshrine.registry.block.soil_shrine;

import com.github.ztymilk.lanesideshrine.block.IncenseAshCauldronBlock;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

// 香灰炼药锅(incense ash cauldron)类block注册（无独立物品形态，挖掘及中键拾取均对应原版炼药锅）
public final class IncenseAshCauldronRegistry {
    public static final Block INCENSE_ASH_CAULDRON = ModRegistry.registerBlockWithoutItem(
            "incense_ash_cauldron",
            IncenseAshCauldronBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)
                    .lightLevel(state -> IncenseAshCauldronBlock.isLit(state) ? 3 : 0));

    public static void initialize() {
    }
}
