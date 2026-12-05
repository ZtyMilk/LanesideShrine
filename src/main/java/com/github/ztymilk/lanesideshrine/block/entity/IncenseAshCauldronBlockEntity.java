package com.github.ztymilk.lanesideshrine.block.entity;

import com.github.ztymilk.lanesideshrine.block.IncenseAshCauldronBlock;
import com.github.ztymilk.lanesideshrine.block.shrine.IncenseSourceTracker;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.IncenseAshCauldronBlockEntityRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 香灰炼药锅方块实体：每层燃烧 20 分钟（24000 ticks），烧尽一层降一层；
 * 全部层数燃尽后恢复为原版空炼药锅。中途补灰时仅叠加层数，不重置当前层已消耗进度。
 */
public class IncenseAshCauldronBlockEntity extends BlockEntity {
    public static final int TICKS_PER_LAYER = 20 * 60 * 20; // 20 分钟 = 24000 ticks
    public static final int REPEL_RADIUS = IncenseSourceTracker.DEFAULT_REPEL_RADIUS;

    private static final String REMAINING_LAYER_TICKS_KEY = "RemainingLayerTicks";
    private static final int SAVE_INTERVAL_TICKS = 200;

    private int remainingLayerTicks = TICKS_PER_LAYER;

    public IncenseAshCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(IncenseAshCauldronBlockEntityRegistry.INCENSE_ASH_CAULDRON, pos, state);
    }

    public void onIgnited() {
        IncenseSourceTracker.setActive(this.level, this.worldPosition, REPEL_RADIUS);
        this.setChanged();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        boolean lit = IncenseAshCauldronBlock.isLit(this.getBlockState());
        IncenseSourceTracker.setActive(this.level, this.worldPosition, lit ? REPEL_RADIUS : 0);
    }

    @Override
    public void setRemoved() {
        IncenseSourceTracker.setActive(this.level, this.worldPosition, 0);
        super.setRemoved();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean lit = IncenseAshCauldronBlock.isLit(state);
        IncenseSourceTracker.setActive(serverLevel, pos, lit ? REPEL_RADIUS : 0);
        if (!lit) {
            return;
        }

        if (--this.remainingLayerTicks > 0) {
            if (this.remainingLayerTicks % SAVE_INTERVAL_TICKS == 0) {
                this.setChanged();
            }
            return;
        }

        int currentLevel = state.getValue(IncenseAshCauldronBlock.LEVEL);
        if (currentLevel > IncenseAshCauldronBlock.MIN_LEVEL) {
            this.remainingLayerTicks = TICKS_PER_LAYER;
            serverLevel.setBlock(
                    pos,
                    state.setValue(IncenseAshCauldronBlock.LEVEL, currentLevel - 1),
                    Block.UPDATE_ALL);
            this.setChanged();
            return;
        }

        IncenseSourceTracker.setActive(serverLevel, pos, 0);
        serverLevel.sendParticles(
                ParticleTypes.SMOKE,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                6,
                0.15,
                0.05,
                0.15,
                0.01);
        serverLevel.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.35F, 1.0F);
        serverLevel.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int loaded = input.getIntOr(REMAINING_LAYER_TICKS_KEY, TICKS_PER_LAYER);
        this.remainingLayerTicks = Math.clamp(loaded, 1, TICKS_PER_LAYER);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(REMAINING_LAYER_TICKS_KEY, this.remainingLayerTicks);
    }
}
