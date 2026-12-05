package com.github.ztymilk.lanesideshrine.block;

import com.github.ztymilk.lanesideshrine.block.cauldron.IncenseAshCauldronInteractions;
import com.github.ztymilk.lanesideshrine.block.entity.IncenseAshCauldronBlockEntity;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.IncenseAshCauldronBlockEntityRegistry;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 香灰炼药锅方块：支持 1~3 层香灰与点燃态（不可扑灭，雨天照常燃烧）。
 * 交互表由 IncenseAshCauldronInteractions 独立注入，计时由 IncenseAshCauldronBlockEntity 维护。
 */
public class IncenseAshCauldronBlock extends AbstractCauldronBlock implements EntityBlock {
    public static final MapCodec<IncenseAshCauldronBlock> CODEC = simpleCodec(IncenseAshCauldronBlock::new);
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 3;
    public static final IntegerProperty LEVEL = LayeredCauldronBlock.LEVEL;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public IncenseAshCauldronBlock(Properties properties) {
        super(properties, IncenseAshCauldronInteractions.INCENSE_ASH);
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, MIN_LEVEL).setValue(LIT, false));
    }

    public static boolean isLit(BlockState state) {
        return state.hasProperty(LIT) && state.getValue(LIT);
    }

    public static double getAshSurfaceHeight(BlockState state) {
        return (6.0 + state.getValue(LEVEL) * 3.0) / 16.0;
    }

    @Override
    protected MapCodec<? extends AbstractCauldronBlock> codec() {
        return CODEC;
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return getAshSurfaceHeight(state);
    }

    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(LEVEL) >= MAX_LEVEL;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(LEVEL);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Items.CAULDRON);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state)) {
            return;
        }
        double surfaceY = pos.getY() + getAshSurfaceHeight(state);
        int smokeCount = 1 + (random.nextFloat() < 0.45F ? 1 : 0);
        for (int i = 0; i < smokeCount; i++) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
            level.addParticle(ParticleTypes.SMOKE, x, surfaceY + 0.02, z, 0.0, 0.018, 0.0);
        }
        if (random.nextFloat() < 0.22F) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.42;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.42;
            level.addParticle(ParticleTypes.WHITE_ASH, x, surfaceY + 0.03, z, 0.0, 0.01, 0.0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL, LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IncenseAshCauldronBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide() || blockEntityType != IncenseAshCauldronBlockEntityRegistry.INCENSE_ASH_CAULDRON) {
            return null;
        }
        return (lvl, pos, st, be) -> ((IncenseAshCauldronBlockEntity) be).serverTick(lvl, pos, st);
    }
}
